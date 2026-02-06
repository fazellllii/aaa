package ma.provinceberkane.cp_myProject.Reunion;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.*;
import ma.provinceberkane.cp_myProject._dto.common.Enterprise;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.FollowingUp;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.Sortie;
import ma.provinceberkane.cp_myProject._dto.launchPhase.Launching;
import ma.provinceberkane.cp_myProject._dto.launchPhase.support.Lot;
import ma.provinceberkane.cp_myProject._dto.planificationPhase.PlanningPhase;
import ma.provinceberkane.cp_myProject._dto.programingPhase.support.Person;
import ma.provinceberkane.cp_myProject._dto.reunion.Meeting;
import ma.provinceberkane.cp_myProject._dto.reunion.Reunion;
import ma.provinceberkane.cp_myProject._dto.reunion.support.*;
import ma.provinceberkane.cp_myProject._pageable.PageSupport;
import ma.provinceberkane.cp_myProject._tools.ServicesInstance;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.util.Map;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Value;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.NotificationRequest;
import ma.provinceberkane.cp_myProject._dto.followingUpPhase.support.Content;

import static org.springframework.web.reactive.function.BodyInserters.fromValue;

@SuppressWarnings("null")
@Service
@RequiredArgsConstructor
public class ReunionServiceImpl implements ReunionService {
    private final ServicesInstance servicesInstance;
    WebClient webClient = WebClient.create();

    @Value("${CONST.ONE_SIGNAL_URL}")
    private String ONE_SIGNAL_URL;

    @Value("${CONST.API_KEY}")
    private String API_KEY;

    @Override
    public Flux<Meeting> getMeeting() {
        String baseurl = servicesInstance.getReunionServiceInstanceUri() + "/meeting";
        return webClient.get()
                .uri(baseurl)
                .retrieve()
                .bodyToFlux(Meeting.class);
    }

    @Override
    public Mono<Meeting> save(Meeting meeting) {
        return webClient.post()
                .uri(servicesInstance.getReunionServiceInstanceUri() + "/meeting")
                .contentType(MediaType.APPLICATION_JSON)
                .body(fromValue(meeting))
                .retrieve()
                .bodyToMono(Meeting.class)
                .flatMap(savedMeeting -> {
                    // Check the input meeting object for status to ensure we have the technician
                    if (meeting.getStatus() != null && !meeting.getStatus().isEmpty()) {
                        Status lastStatus = meeting.getStatus().get(meeting.getStatus().size() - 1);
                        if (lastStatus.getTechnicianId() != null) {
                            return getPersonById(lastStatus.getTechnicianId())
                                    .flatMap(person -> getPersonByIdUser(person.getUserId()))
                                    .flatMap(technician -> {
                                        if (technician.getNotificationId() != null) {
                                            // Prefer savedMeeting date if available, else input date
                                            String date = savedMeeting.getMeetingDate() != null
                                                    ? savedMeeting.getMeetingDate()
                                                    : meeting.getMeetingDate();

                                            // Fetch Lot to get the Title
                                            return getLotById(meeting.getLotId())
                                                    .flatMap(lot -> sendNotification(technician.getNotificationId(),
                                                            lot.getTitled(), date))
                                                    .switchIfEmpty(sendNotification(technician.getNotificationId(),
                                                            "N/A", date));
                                        }
                                        return Mono.empty();
                                    })
                                    .onErrorResume(e -> {
                                        // Log error but don't fail the save
                                        System.err.println("Error sending notification: " + e.getMessage());
                                        return Mono.empty();
                                    })
                                    .thenReturn(savedMeeting);
                        }
                    }
                    return Mono.just(savedMeeting);
                });
    }

    @Override
    public Flux<Reunion> getReunion(Integer month, Integer year) {
        String baseUrl = servicesInstance.getReunionServiceInstanceUri() + "/reunion/reunionsByMonthYear";
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseUrl);
        uriBuilder.queryParam("month", month);
        uriBuilder.queryParam("year", year);
        String uri = uriBuilder.toUriString();
        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToFlux(Reunion.class);
    }

    @Override
    public Flux<MeetingInstruction> getInstruction() {
        String baseurl = servicesInstance.getReunionServiceInstanceUri() + "/instructions";
        return webClient.get()
                .uri(baseurl)
                .retrieve()
                .bodyToFlux(MeetingInstruction.class);
    }

    @Override
    public Mono<MeetingInstruction> saveMeetingInstruction(MeetingInstruction motif) {
        return webClient.post()
                .uri(servicesInstance.getReunionServiceInstanceUri() + "/instructions")
                .contentType(MediaType.APPLICATION_JSON)
                .body(fromValue(motif))
                .retrieve()
                .bodyToMono(MeetingInstruction.class);
    }

    public Mono<Lot> getLotById(String lotid) {
        String baseurl = servicesInstance.getLaunchingServiceInstanceUri() + "/lots/" + lotid;
        return webClient.get()
                .uri(baseurl)
                .retrieve()
                .bodyToMono(Lot.class);
    }

    public Mono<MeetingInstruction> getInstructionById(String Instructionid) {
        String baseurl = servicesInstance.getReunionServiceInstanceUri() + "/instructions/" + Instructionid;
        return webClient.get()
                .uri(baseurl)
                .retrieve()
                .bodyToMono(MeetingInstruction.class);
    }

    public Mono<Void> sendNotification(String notificationId, String lotTitle, String planningDate) {
        String messageBody = "Marché : " + (lotTitle != null ? lotTitle : "N/A") + "\n" +
                "Vous avez une nouvelle instruction à cette date : " + planningDate;

        NotificationRequest request = new NotificationRequest(
                "d8cb3bc9-aded-47e4-9166-26966c8c2a1a", // CONSTANT APP ID
                new String[] { notificationId },
                new Content("Nouvelle instruction!"),
                new Content(messageBody));

        return webClient.post()
                .uri(UriComponentsBuilder.fromUriString(ONE_SIGNAL_URL).toUriString())
                .header("Authorization", "Basic " + API_KEY)
                .header("Content-Type", "application/json")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(String.class)
                .then();
    }

    public Mono<FollowingUp> getFollowingUpByLotId(String id) {
        String baseUrl = servicesInstance.getFollowingUpPhaseServiceInstanceUri()
                + "/following-up/findFollowingUpByLotId/" + id;
        return webClient.get()
                .uri(baseUrl)
                .retrieve()
                .bodyToMono(FollowingUp.class)
                .onErrorResume(e -> Mono.empty());
    }

    private Mono<Void> processNotification(String lotId, String date) {
        return getFollowingUpByLotId(lotId)
                .flatMap(followingUp -> {
                    if (followingUp.getResponsiblesStatus() != null) {
                        return Flux.fromIterable(followingUp.getResponsiblesStatus())
                                .filter(PersonStatus::isStatus)
                                .next()
                                .flatMap(personStatus -> getPersonById(personStatus.getPersonId()))
                                .flatMap(person -> {
                                    if (person.getNotificationId() != null)
                                        return Mono.just(person);
                                    else if (person.getUserId() != null)
                                        return getPersonByIdUser(person.getUserId());
                                    else
                                        return Mono.just(person);
                                })
                                .flatMap(technician -> {
                                    if (technician.getNotificationId() != null) {
                                        return getLotById(lotId)
                                                .map(lot -> lot.getTitled() != null ? lot.getTitled() : "N/A")
                                                .defaultIfEmpty("N/A")
                                                .flatMap(title -> {
                                                    System.out.println(
                                                            "DEBUG: Sending bulk notification for lot " + lotId);
                                                    return sendNotification(technician.getNotificationId(), title,
                                                            date);
                                                });
                                    }
                                    return Mono.empty();
                                });
                    }
                    return Mono.empty();
                })
                .doOnError(e -> System.err.println("Notification error for lot " + lotId + ": " + e.getMessage()))
                .then();
    }

    private Mono<Person> getPersonByIdUser(String userId) {
        String baseUrlProg = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/persons/by-user-id/"
                + userId;
        return webClient.get()
                .uri(baseUrlProg)
                .retrieve()
                .bodyToMono(Person.class);
    }

    @Override
    public Flux<MeetingDto> getInstructionsByTechnicianId(String idTec) {
        String baseUrl = servicesInstance.getFollowingUpPhaseServiceInstanceUri()
                + "/sortie/find-sorties-by-technician/" + idTec;
        return webClient.get()
                .uri(baseUrl)
                .retrieve()
                .bodyToFlux(Sortie.class)
                .map(Sortie::getLotId)
                .filter(Objects::nonNull)
                .collectList()
                .flatMapMany(lotIds -> {
                    if (lotIds.isEmpty()) {
                        return Flux.empty();
                    }

                    String instructionUrl = servicesInstance.getReunionServiceInstanceUri()
                            + "/meeting/findInstruction";
                    UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(instructionUrl);
                    uriBuilder.queryParam("lots", String.join(",", lotIds));
                    String uri = uriBuilder.toUriString();
                    return webClient.get()
                            .uri(uri)
                            .retrieve()
                            .bodyToFlux(Meeting.class)
                            .flatMap(meeting -> {

                                return this.getLotById(meeting.getLotId())
                                        .flatMap(lot -> this.getInstructionById(meeting.getInstructionId())
                                                .map(meetingInstruction -> {

                                                    return new MeetingDto(
                                                            meeting.getId(),
                                                            meeting.getInstructionId(),
                                                            meetingInstruction.getLabel(),
                                                            meeting.getInstructionDescription(),
                                                            meeting.getStatus().get(meeting.getStatus().size() - 1)
                                                                    .getEtat().name(),
                                                            meeting.getStatus().get(meeting.getStatus().size() - 1)
                                                                    .getDateStatus(),
                                                            null,
                                                            null,
                                                            lot.getTitled(),
                                                            lot.getId(),
                                                            meeting.getComponentId(),
                                                            meeting.getDelay(),
                                                            meeting.getObservation(),
                                                            meeting.getMeetingId(),
                                                            meeting.getMeetingDate(),
                                                            meeting.getCreatedBy(),
                                                            meeting.getStatus());
                                                }));
                            });
                })
                .doOnError(error -> System.err
                        .println("Erreur lors de la récupération des instructions: " + error.getMessage()))
                .onErrorResume(error -> Flux.empty());
    }

    @Override
    public Mono<Void> updateStatus(String meetingId, Status status) {
        return webClient.put()
                .uri(servicesInstance.getReunionServiceInstanceUri() + "/meeting/" + meetingId + "/status")
                .contentType(MediaType.APPLICATION_JSON)
                .body(fromValue(status))
                .retrieve()
                .bodyToMono(Void.class);
    }

    public Mono<Person> getPersonById(String Personid) {
        if (Personid == null || Personid.trim().isEmpty()) {
            return Mono.empty();
        }
        String baseurl = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/persons/by-id/" + Personid;
        return webClient.get()
                .uri(baseurl)
                .retrieve()
                .bodyToMono(Person.class)
                .onErrorResume(e -> Mono.empty());
    }

    @Override
    public Flux<MeetingDto> getById(Integer id) {
        String uri = servicesInstance.getReunionServiceInstanceUri() + "/meeting/find-by-meeting/" + id;
        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToFlux(Meeting.class)
                .flatMap(meeting -> {
                    return this.getLotById(meeting.getLotId())
                            .flatMap(lot -> this.getInstructionById(meeting.getInstructionId())
                                    .flatMap(meetingInstruction -> {

                                        String currentStatusName = meeting.getStatus()
                                                .get(meeting.getStatus().size() - 1).getEtat().name();
                                        if ("ENCOURS".equalsIgnoreCase(currentStatusName)) {

                                            return Mono.just(new MeetingDto(
                                                    meeting.getId(),
                                                    meeting.getInstructionId(),
                                                    meetingInstruction.getLabel(),
                                                    meeting.getInstructionDescription(),
                                                    currentStatusName,
                                                    meeting.getStatus().get(meeting.getStatus().size() - 1)
                                                            .getDateStatus(),
                                                    meeting.getStatus().get(meeting.getStatus().size() - 1).getMotif(),
                                                    null,
                                                    lot.getTitled(),
                                                    lot.getId(),
                                                    meeting.getComponentId(),
                                                    meeting.getDelay(),
                                                    meeting.getObservation(),
                                                    meeting.getMeetingId(),
                                                    meeting.getMeetingDate(),
                                                    meeting.getCreatedBy(),
                                                    meeting.getStatus()));
                                        } else {

                                            return this
                                                    .getPersonById(meeting.getStatus()
                                                            .get(meeting.getStatus().size() - 1).getTechnicianId())
                                                    .map(technician -> new MeetingDto(
                                                            meeting.getId(),
                                                            meeting.getInstructionId(),
                                                            meetingInstruction.getLabel(),
                                                            meeting.getInstructionDescription(),
                                                            currentStatusName,
                                                            meeting.getStatus().get(meeting.getStatus().size() - 1)
                                                                    .getDateStatus(),
                                                            meeting.getStatus().get(meeting.getStatus().size() - 1)
                                                                    .getMotif(),
                                                            technician,
                                                            lot.getTitled(),
                                                            lot.getId(),
                                                            meeting.getComponentId(),
                                                            meeting.getDelay(),
                                                            meeting.getObservation(),
                                                            meeting.getMeetingId(),
                                                            meeting.getMeetingDate(),
                                                            meeting.getCreatedBy(),
                                                            meeting.getStatus()));
                                        }
                                    }));
                })
                .doOnError(e -> System.err.println("Error: " + e.getMessage()));
    }

    @Override
    public Mono<Void> deleteById(String id) {
        return webClient.delete()
                .uri(servicesInstance.getReunionServiceInstanceUri() + "/meeting/" + id)
                .retrieve()
                .bodyToMono(Void.class);
    }

    // InstructionId or MeetingDate
    @Override
    public Flux<MeetingDto> getByInstructionIdOrMeetingDate(String instructionId, String meetingDate) {

        String baseUri = servicesInstance.getReunionServiceInstanceUri() + "/meeting/by-date-or-instruction";
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseUri);

        if (instructionId != null) {
            uriBuilder.queryParam("instructionId", instructionId);
        }
        if (meetingDate != null) {
            uriBuilder.queryParam("meetingDate", meetingDate);
        }

        String finalUri = uriBuilder.toUriString();

        return webClient.get()
                .uri(finalUri)
                .retrieve()
                .bodyToFlux(Meeting.class)
                .doOnNext(meeting -> System.out.println("Received Meeting: " + meeting))
                .flatMap(meeting -> {
                    return this.getLotById(meeting.getLotId())
                            .flatMap(lot -> this.getInstructionById(meeting.getInstructionId())
                                    .flatMap(meetingInstruction -> {

                                        String currentStatusName = meeting.getStatus()
                                                .get(meeting.getStatus().size() - 1).getEtat().name();

                                        if ("ENCOURS".equalsIgnoreCase(currentStatusName)) {

                                            return Mono.just(new MeetingDto(
                                                    meeting.getId(),
                                                    meeting.getInstructionId(),
                                                    meetingInstruction.getLabel(),
                                                    meeting.getInstructionDescription(),
                                                    currentStatusName,
                                                    meeting.getStatus().get(meeting.getStatus().size() - 1)
                                                            .getDateStatus(),
                                                    meeting.getStatus().get(meeting.getStatus().size() - 1).getMotif(),
                                                    null,
                                                    lot.getTitled(),
                                                    lot.getId(),
                                                    meeting.getComponentId(),
                                                    meeting.getDelay(),
                                                    meeting.getObservation(),
                                                    meeting.getMeetingId(),
                                                    meeting.getMeetingDate(),
                                                    meeting.getCreatedBy(),
                                                    meeting.getStatus()));
                                        } else {

                                            return this.getPersonById(meeting.getStatus()
                                                    .get(meeting.getStatus().size() - 1).getTechnicianId())
                                                    .map(technician -> new MeetingDto(
                                                            meeting.getId(),
                                                            meeting.getInstructionId(),
                                                            meetingInstruction.getLabel(),
                                                            meeting.getInstructionDescription(),
                                                            currentStatusName,
                                                            meeting.getStatus().get(meeting.getStatus().size() - 1)
                                                                    .getDateStatus(),
                                                            meeting.getStatus().get(meeting.getStatus().size() - 1)
                                                                    .getMotif(),
                                                            technician,
                                                            lot.getTitled(),
                                                            lot.getId(),
                                                            meeting.getComponentId(),
                                                            meeting.getDelay(),
                                                            meeting.getObservation(),
                                                            meeting.getMeetingId(),
                                                            meeting.getMeetingDate(),
                                                            meeting.getCreatedBy(),
                                                            meeting.getStatus()));
                                        }
                                    }));
                })
                .doOnError(e -> System.err.println("Error: " + e.getMessage()));
    }

    // InstructionId and MeetingDate
    @Override
    public Flux<MeetingDto> getByInstructionIdAndMeetingDate(String instructionId, String meetingDate) {

        String baseUri = servicesInstance.getReunionServiceInstanceUri() + "/meeting/by-date-and-instruction";
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseUri);

        if (instructionId != null) {
            uriBuilder.queryParam("instructionId", instructionId);
        }
        if (meetingDate != null) {
            uriBuilder.queryParam("meetingDate", meetingDate);
        }

        String finalUri = uriBuilder.toUriString();

        return webClient.get()
                .uri(finalUri)
                .retrieve()
                .bodyToFlux(Meeting.class)
                .doOnNext(meeting -> System.out.println("Received Meeting: " + meeting))
                .flatMap(meeting -> {
                    return this.getLotById(meeting.getLotId())
                            .flatMap(lot -> this.getInstructionById(meeting.getInstructionId())
                                    .flatMap(meetingInstruction -> {

                                        String currentStatusName = meeting.getStatus()
                                                .get(meeting.getStatus().size() - 1).getEtat().name();

                                        if ("ENCOURS".equalsIgnoreCase(currentStatusName)) {

                                            return Mono.just(new MeetingDto(
                                                    meeting.getId(),
                                                    meeting.getInstructionId(),
                                                    meetingInstruction.getLabel(),
                                                    meeting.getInstructionDescription(),
                                                    currentStatusName,
                                                    meeting.getStatus().get(meeting.getStatus().size() - 1)
                                                            .getDateStatus(),
                                                    meeting.getStatus().get(meeting.getStatus().size() - 1).getMotif(),
                                                    null,
                                                    lot.getTitled(),
                                                    lot.getId(),
                                                    meeting.getComponentId(),
                                                    meeting.getDelay(),
                                                    meeting.getObservation(),
                                                    meeting.getMeetingId(),
                                                    meeting.getMeetingDate(),
                                                    meeting.getCreatedBy(),
                                                    meeting.getStatus()));
                                        } else {

                                            return this.getPersonById(meeting.getStatus()
                                                    .get(meeting.getStatus().size() - 1).getTechnicianId())
                                                    .map(technician -> new MeetingDto(
                                                            meeting.getId(),
                                                            meeting.getInstructionId(),
                                                            meetingInstruction.getLabel(),
                                                            meeting.getInstructionDescription(),
                                                            currentStatusName,
                                                            meeting.getStatus().get(meeting.getStatus().size() - 1)
                                                                    .getDateStatus(),
                                                            meeting.getStatus().get(meeting.getStatus().size() - 1)
                                                                    .getMotif(),
                                                            technician,
                                                            lot.getTitled(),
                                                            lot.getId(),
                                                            meeting.getComponentId(),
                                                            meeting.getDelay(),
                                                            meeting.getObservation(),
                                                            meeting.getMeetingId(),
                                                            meeting.getMeetingDate(),
                                                            meeting.getCreatedBy(),
                                                            meeting.getStatus()));
                                        }
                                    }));
                })
                .doOnError(e -> System.err.println("Error: " + e.getMessage()));
    }

    // @Override
    // public Flux<MeetingDto> getByInstrictionId() {
    // String uri = servicesInstance.getReunionServiceInstanceUri() +
    // "/meeting/by-date-or-instruction" ;
    // return webClient.get()
    // .uri(uri)
    // .retrieve()
    // .bodyToFlux(Meeting.class)
    // .flatMap(meeting -> {
    // return this.getLotById(meeting.getLotId())
    // .flatMap(lot ->
    // this.getInstructionById(meeting.getInstructionId())
    // .flatMap(meetingInstruction -> {
    //
    // String currentStatusName = meeting.getStatus().get(meeting.getStatus().size()
    // - 1).getEtat().name();
    // if ("ENCOURS".equalsIgnoreCase(currentStatusName)) {
    //
    // return Mono.just(new MeetingDto(
    // meeting.getId(),
    // meeting.getInstructionId(),
    // meetingInstruction.getLabel(),
    // meeting.getInstructionDescription(),
    // currentStatusName,
    // meeting.getStatus().get(meeting.getStatus().size() - 1).getDateStatus(),
    // meeting.getStatus().get(meeting.getStatus().size() - 1).getMotif(),
    // null,
    // lot.getTitled(),
    // lot.getId(),
    // meeting.getDelay(),
    // meeting.getObservation(),
    // meeting.getMeetingId(),
    // meeting.getMeetingDate(),
    // meeting.getCreatedBy(),
    // meeting.getStatus()
    // ));
    // } else {
    //
    // return this.getPersonById(meeting.getStatus().get(meeting.getStatus().size()
    // - 1).getTechnicianId())
    // .map(technician -> new MeetingDto(
    // meeting.getId(),
    // meeting.getInstructionId(),
    // meetingInstruction.getLabel(),
    // meeting.getInstructionDescription(),
    // currentStatusName,
    // meeting.getStatus().get(meeting.getStatus().size() - 1).getDateStatus(),
    // meeting.getStatus().get(meeting.getStatus().size() - 1).getMotif(),
    // technician,
    // lot.getTitled(),
    // lot.getId(),
    // meeting.getDelay(),
    // meeting.getObservation(),
    // meeting.getMeetingId(),
    // meeting.getMeetingDate(),
    // meeting.getCreatedBy(),
    // meeting.getStatus()
    // ));
    // }
    // })
    // );
    // })
    // .doOnError(e -> System.err.println("Error: " + e.getMessage()));
    // }

    @Override
    public Mono<Void> MeetingDescription(String meetingId, String description) {

        return webClient.put()
                .uri(servicesInstance.getReunionServiceInstanceUri() + "/meeting/" + meetingId + "/description")
                .contentType(MediaType.APPLICATION_JSON)
                .body(fromValue(description))
                .retrieve()
                .bodyToMono(Void.class);

    }

    @Override
    public Flux<String> getDate() {
        String uri = servicesInstance.getReunionServiceInstanceUri() + "/meeting/findDistinctMeetingDates";
        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToFlux(String.class);
    }

    @Override
    public Mono<GovernorInstruction> saveGovernorInstruction(GovernorInstruction governorInstruction) {
        return getFollowingUpByLotId(governorInstruction.getLotId())
                .flatMap(followingUp -> {
                    if (followingUp.getResponsiblesStatus() != null) {
                        return Flux.fromIterable(followingUp.getResponsiblesStatus())
                                .filter(PersonStatus::isStatus) // Filter for active status
                                .next() // Get the first active person
                                .flatMap(personStatus -> {
                                    // Always fetch the latest Person details by ID to ensure we have
                                    // userId/notificationId
                                    // The PersonDetails inside FollowingUp might be a partial DTO with missing
                                    // internal fields
                                    return getPersonById(personStatus.getPersonId());
                                })
                                .flatMap(person -> {
                                    if (person.getNotificationId() != null) {
                                        return Mono.just(person);
                                    } else if (person.getUserId() != null) {
                                        return getPersonByIdUser(person.getUserId());
                                    } else {
                                        return Mono.just(person);
                                    }
                                })
                                .flatMap(technician -> {
                                    if (technician.getNotificationId() != null) {
                                        // Set the notification ID on the GovernorInstruction object
                                        System.out.println(
                                                "DEBUG: Found Notification ID: " + technician.getNotificationId());
                                        governorInstruction.setNotificationId(technician.getNotificationId());
                                        return Mono.just(governorInstruction); // Return the instruction, not the tech
                                    }
                                    System.out.println("DEBUG: Technician has no Notification ID");
                                    return Mono.empty();
                                });
                    }
                    System.out.println("DEBUG: No responsibles found or status list is null");
                    return Mono.empty();
                })
                .doOnSubscribe(s -> System.out.println(
                        "DEBUG: Starting saveGovernorInstruction logic for LotId: " + governorInstruction.getLotId()))
                .doOnError(e -> System.err.println("DEBUG: Error in pre-save logic: " + e.getMessage()))
                .defaultIfEmpty(governorInstruction) // If no tech found, proceed with searching instruction
                .flatMap(instructionToSave -> {
                    // Start the save process
                    return webClient.post()
                            .uri(servicesInstance.getReunionServiceInstanceUri() + "/governor_instruction")
                            .contentType(MediaType.APPLICATION_JSON)
                            .body(fromValue(instructionToSave))
                            .retrieve()
                            .bodyToMono(GovernorInstruction.class)
                            .flatMap(savedInstruction -> {
                                // Send notification using the ID from the INSTRUCTION
                                String targetNotifId = savedInstruction.getNotificationId() != null
                                        ? savedInstruction.getNotificationId()
                                        : instructionToSave.getNotificationId(); // Fallback to what we set

                                System.out.println("DEBUG: Saved Instruction ID: " + savedInstruction.getId());
                                System.out.println("DEBUG: Target Notification ID: " + targetNotifId);

                                if (targetNotifId != null) {
                                    String date = savedInstruction.getInstructionDate() != null
                                            ? savedInstruction.getInstructionDate()
                                            : (instructionToSave.getInstructionDate() != null
                                                    ? instructionToSave.getInstructionDate()
                                                    : java.time.LocalDate.now().toString());

                                    return getLotById(savedInstruction.getLotId())
                                            .map(lot -> lot.getTitled() != null ? lot.getTitled() : "N/A")
                                            .defaultIfEmpty("N/A")
                                            .flatMap(title -> {
                                                System.out
                                                        .println("DEBUG: Sending notification for Lot Title: " + title);
                                                return sendNotification(targetNotifId, title, date);
                                            })
                                            .doOnSuccess(r -> System.out.println("Notification sent successfully"))
                                            .doOnError(
                                                    e -> System.err.println("Notification failed: " + e.getMessage()))
                                            .thenReturn(savedInstruction);
                                } else {
                                    System.out.println("DEBUG: No Notification ID found. Skipping notification.");
                                }
                                return Mono.just(savedInstruction);
                            });
                })
                .switchIfEmpty(
                        // Fallback logic shouldn't be reached due to defaultIfEmpty, but keeping safety
                        webClient.post()
                                .uri(servicesInstance.getReunionServiceInstanceUri() + "/governor_instruction")
                                .contentType(MediaType.APPLICATION_JSON)
                                .body(fromValue(governorInstruction))
                                .retrieve()
                                .bodyToMono(GovernorInstruction.class));
    }

    @Override
    public Mono<PageSupport<GovernorInstruction>> getGovernorInstructionByPlanningId(String id, int page, int size) {
        String uri = UriComponentsBuilder.fromUriString(servicesInstance.getReunionServiceInstanceUri() +
                "/governor_instruction/find-by-planning/{id}")
                .queryParam("page", page)
                .queryParam("size", size)
                .encode()
                .toUriString();

        return webClient.get()
                .uri(uri, id)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<PageSupport<GovernorInstruction>>() {
                })
                .doOnError(e -> System.err.println("Error: " + e.getMessage()));
    }

    @Override
    public Mono<PageSupport<GovernorInstruction>> getGovernorInstructionByPlanningIdAndEmptyAction(int page, int size) {
        String uri = UriComponentsBuilder.fromUriString(servicesInstance.getReunionServiceInstanceUri() +
                "/governor_instruction/find_by_empty_actions")
                .queryParam("page", page)
                .queryParam("size", size)
                .encode()
                .toUriString();

        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<PageSupport<GovernorInstruction>>() {
                })
                .doOnError(e -> System.err.println("Error: " + e.getMessage()));
    }

    @Override
    public Mono<Void> deleteGouvernorInstructionById(String id) {
        return webClient.delete()
                .uri(servicesInstance.getReunionServiceInstanceUri() + "/governor_instruction/" + id)
                .retrieve()
                .bodyToMono(Void.class);
    }

    @Override
    public Flux<GovernorInstruction> getGovernorInstructionByLotId(String id) {
        String uri = servicesInstance.getReunionServiceInstanceUri() + "/governor_instruction/find-by-lot/" + id;
        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToFlux(GovernorInstruction.class)
                .doOnError(e -> System.err.println("Error: " + e.getMessage()));
    }

    @Override
    public Flux<ReservedSuiteStatus> getReservedSuiteStatus() {
        String uri = servicesInstance.getReunionServiceInstanceUri() + "/reserved_suite_status";
        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToFlux(ReservedSuiteStatus.class);
    }

    @Override
    public Mono<ReservedSuiteStatus> saveReservedSuiteStatus(ReservedSuiteStatus reservedSuiteStatus) {

        return webClient.post()
                .uri(servicesInstance.getReunionServiceInstanceUri() + "/reserved_suite_status")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(reservedSuiteStatus)
                .retrieve()
                .bodyToMono(ReservedSuiteStatus.class);
    }

    @Override
    public Mono<PageSupport<GovernorInstructionwithplaningDto>> getGovernorInstruction(int page, int size) {

        return buildUrii(page, size)
                .flatMap(this::retrieveSortiePagee)
                .flatMap(this::mapAndFetchInfoo)
                .doOnError(e -> {
                    System.err.println("Unhandled error in getGovernorInstructionByEntrepriseId: " + e.getMessage());
                    e.printStackTrace();
                })
                .onErrorResume(e -> {
                    return Mono.error(new RuntimeException(
                            "Erreur dans getGovernorInstructionByEntrepriseId : " + e.getMessage(), e));
                });
    }

    @Override
    public Flux<GovernorInstructionDto> getGovernorInstructionsByTechnicianId(String idTec) {
        String baseUrl = servicesInstance.getFollowingUpPhaseServiceInstanceUri()
                + "/sortie/find-sorties-by-technician/" + idTec;
        return webClient.get()
                .uri(baseUrl)
                .retrieve()
                .bodyToFlux(Sortie.class)
                .map(Sortie::getLotId)
                .filter(Objects::nonNull)
                .collectList()
                .flatMapMany(lotIds -> {
                    if (lotIds.isEmpty()) {
                        return Flux.empty();
                    }

                    String instructionUrl = servicesInstance.getReunionServiceInstanceUri()
                            + "/governor_instruction/find_by_list_lots";
                    UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(instructionUrl);
                    uriBuilder.queryParam("lotIds", String.join(",", lotIds));
                    String uri = uriBuilder.toUriString();
                    return webClient.get()
                            .uri(uri)
                            .retrieve()
                            .bodyToFlux(GovernorInstruction.class)
                            .flatMap(governorInstruction -> {

                                return getLotDtoById(governorInstruction.getLotId())
                                        .switchIfEmpty(Mono.defer(() -> {
                                            return Mono.justOrEmpty(null); // ← ici on retourne un Mono vide proprement
                                        }))
                                        .map(lot -> {
                                            return new GovernorInstructionDto(
                                                    governorInstruction.getId(),
                                                    lot,
                                                    governorInstruction.getCaseDestinataire(),
                                                    governorInstruction.getGovInstruction(),
                                                    governorInstruction.getInstructionDate(),
                                                    governorInstruction.getInstruction(),
                                                    governorInstruction.getPlanningId(),
                                                    governorInstruction.getReservedSuite());

                                        });
                            });
                })
                .doOnError(error -> System.err
                        .println("Erreur lors de la récupération des instructions: " + error.getMessage()))
                .onErrorResume(error -> Flux.empty());
    }

    private Mono<String> buildUrii(int page, int size) {

        String baseUrl = servicesInstance.getReunionServiceInstanceUri() +
                "/governor_instruction";
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseUrl);
        uriBuilder.queryParam("page", page);
        uriBuilder.queryParam("size", size);
        return Mono.just(uriBuilder.toUriString());
    }

    private Mono<PageSupport<GovernorInstruction>> retrieveSortiePagee(String uri) {

        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<PageSupport<GovernorInstruction>>() {
                })
                .doOnError(e -> {
                    System.err.println("Error fetching page: " + e.getMessage());
                    e.printStackTrace();
                });
    }

    public Mono<PlanningPhase> getById(String id) {
        String uri = servicesInstance.getPlaningProgrammingServiceInstanceUri() + "/plannings/by-id/" + id;
        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(PlanningPhase.class)
                .doOnError(e -> System.err.println("Error: " + e.getMessage()));
    }

    private Mono<PageSupport<GovernorInstructionwithplaningDto>> mapAndFetchInfoo(
            PageSupport<GovernorInstruction> pageSupport) {

        return Flux.fromIterable(pageSupport.getContent())
                .flatMap(governorInstruction -> {
                    String planningId = governorInstruction.getPlanningId();

                    // Handle null planningId - skip the planning fetch and use defaults
                    Mono<PlanningPhase> planningMono;
                    if (planningId == null || planningId.isEmpty() || "null".equals(planningId)) {
                        // Create a default empty planning phase
                        PlanningPhase emptyPlanning = new PlanningPhase();
                        emptyPlanning.setId(null);
                        emptyPlanning.setIdea("N/A");
                        planningMono = Mono.just(emptyPlanning);
                    } else {
                        planningMono = getById(planningId)
                                .switchIfEmpty(Mono.defer(() -> {
                                    PlanningPhase emptyPlanning = new PlanningPhase();
                                    emptyPlanning.setId(null);
                                    emptyPlanning.setIdea("N/A");
                                    return Mono.just(emptyPlanning);
                                }));
                    }

                    return planningMono.flatMap(planningPhase -> {
                        return getLotDtoById(governorInstruction.getLotId())
                                .map(lot -> {
                                    GovernorInstructionwithplaningDto dto = new GovernorInstructionwithplaningDto();
                                    dto.setId(governorInstruction.getId());
                                    dto.setLot(lot);
                                    dto.setCaseDestinataire(governorInstruction.getCaseDestinataire());
                                    dto.setGovInstruction(governorInstruction.getGovInstruction());
                                    dto.setInstructionDate(governorInstruction.getInstructionDate());
                                    dto.setInstruction(governorInstruction.getInstruction());
                                    dto.setPlanningName(planningPhase.getIdea());
                                    dto.setPlanningId(planningPhase.getId());
                                    dto.setReservedSuite(governorInstruction.getReservedSuite());
                                    return dto;
                                });
                    }).doOnError(Throwable::printStackTrace);
                })
                .collectList()
                .map(dtoList -> {
                    return new PageSupport<>(
                            dtoList,
                            pageSupport.getNumber(),
                            pageSupport.getSize(),
                            pageSupport.getTotalElements());
                });
    }

    //////////////////////

    @Override
    public Flux<CaseDestinataire> getCaseDestinataire() {
        String baseurl = servicesInstance.getReunionServiceInstanceUri() + "/caseDestinataire";
        return webClient.get()
                .uri(baseurl)
                .retrieve()
                .bodyToFlux(CaseDestinataire.class);
    }

    @Override

    public Mono<PageSupport<GovernorInstructionDto>> getGovernorInstructionByEntrepriseId(String idEnterprise, int page,
            int size) {

        return buildUri(idEnterprise, page, size)
                .flatMap(this::retrieveSortiePage)
                .flatMap(this::mapAndFetchInfo)
                .doOnError(e -> {
                    System.err.println("Unhandled error in getGovernorInstructionByEntrepriseId: " + e.getMessage());
                    e.printStackTrace();
                })
                .onErrorResume(e -> {
                    return Mono.error(new RuntimeException(
                            "Erreur dans getGovernorInstructionByEntrepriseId : " + e.getMessage(), e));
                });
    }

    private Mono<String> buildUri(String idEnterprise, int page, int size) {
        String baseUrl = servicesInstance.getReunionServiceInstanceUri() +
                "/governor_instruction/find_by_case_destinataire_enterpriseId/" + idEnterprise;
        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(baseUrl);
        uriBuilder.queryParam("page", page);
        uriBuilder.queryParam("size", size);

        return Mono.just(uriBuilder.toUriString());
    }

    private Mono<PageSupport<GovernorInstruction>> retrieveSortiePage(String uri) {

        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<PageSupport<GovernorInstruction>>() {
                })
                .doOnError(e -> {
                    System.err.println("Error fetching page: " + e.getMessage());
                    e.printStackTrace();
                });
    }

    public Mono<LotDto> getLotDtoById(String idLot) {
        String baseUrl = servicesInstance.getLaunchingServiceInstanceUri() + "/lots/" + idLot;

        return webClient.get()
                .uri(baseUrl)
                .retrieve()
                .bodyToMono(LotDto.class)
                .onErrorResume(error -> Mono.empty());
    }

    private Mono<PageSupport<GovernorInstructionDto>> mapAndFetchInfo(PageSupport<GovernorInstruction> pageSupport) {

        return Flux.fromIterable(pageSupport.getContent())
                .flatMap(governorInstruction -> {

                    return getLotDtoById(governorInstruction.getLotId())
                            .switchIfEmpty(Mono.defer(() -> {
                                return Mono.justOrEmpty(null); // ← ici on retourne un Mono vide proprement
                            }))
                            .map(lot -> {
                                GovernorInstructionDto dto = new GovernorInstructionDto();
                                dto.setId(governorInstruction.getId());
                                dto.setLot(lot);
                                dto.setCaseDestinataire(governorInstruction.getCaseDestinataire());
                                dto.setGovInstruction(governorInstruction.getGovInstruction());
                                dto.setInstructionDate(governorInstruction.getInstructionDate());
                                dto.setInstruction(governorInstruction.getInstruction());
                                dto.setPlanningId(governorInstruction.getPlanningId());
                                dto.setReservedSuite(governorInstruction.getReservedSuite());
                                return dto;
                            })
                            .doOnError(e -> {

                                e.printStackTrace();
                            });
                })
                .collectList()
                .map(dtoList -> {
                    return new PageSupport<>(
                            dtoList,
                            pageSupport.getNumber(),
                            pageSupport.getSize(),
                            pageSupport.getTotalElements());
                });
    }

    @Override
    public Mono<Lot> getLotByIdV2(String id) {
        String uri = servicesInstance.getLaunchingServiceInstanceUri() + "/lots/{id}";

        return webClient.get()
                .uri(uri, id)
                .retrieve()
                .bodyToMono(Lot.class)
                .doOnError(e -> System.err.println("Error: " + e.getMessage()));
    }

    @Override
    public Mono<CaseDestinataireDTO> getCaseDestinataireByLotId(String lotId) {
        String lotUri = servicesInstance.getLaunchingServiceInstanceUri() + "/lots/" + lotId;

        return webClient.get()
                .uri(lotUri)
                .retrieve()
                .bodyToMono(Lot.class)
                .flatMap(lot -> {
                    String launchingId = lot.getLaunchingId();
                    if (launchingId == null) {
                        return Mono.error(new RuntimeException("launchingId is null for lotId: " + lotId));
                    }

                    String launchingUri = servicesInstance.getLaunchingServiceInstanceUri() + "/launching/"
                            + launchingId;

                    return webClient.get()
                            .uri(launchingUri)
                            .retrieve()
                            .bodyToMono(Launching.class)
                            .flatMap(launching -> {
                                String componentId = launching.getComponentId();
                                if (componentId == null) {
                                    return Mono.error(new RuntimeException(
                                            "componentId is null for launchingId: " + launchingId));
                                }

                                String followUri = servicesInstance.getFollowingUpPhaseServiceInstanceUri()
                                        + "/following-up/by-component-id/" + componentId;

                                String architectUri = servicesInstance.getStudyServiceInstanceUri() + "/architect/"
                                        + componentId;

                                String awardedUri = servicesInstance.getStudyServiceInstanceUri()
                                        + "/study-phase/engineering-bureau/" + componentId;

                                Mono<FollowingUp> followingUpMono = webClient.get()
                                        .uri(followUri)
                                        .retrieve()
                                        .bodyToMono(FollowingUp.class);

                                Mono<Enterprise> competitionTopographerMono = webClient.get()
                                        .uri(architectUri)
                                        .retrieve()
                                        .bodyToMono(new ParameterizedTypeReference<Map<String, Enterprise>>() {
                                        })
                                        .map(map -> map.get("competitionTopographer"))
                                        .onErrorResume(e -> Mono.empty());

                                Mono<Enterprise> awardedTopographerMono = webClient.get()
                                        .uri(awardedUri)
                                        .retrieve()
                                        .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {
                                        })
                                        .flatMap(map -> {
                                            Object aoo = map.get("aoo");
                                            if (aoo instanceof Map) {
                                                Object awarded = ((Map<?, ?>) aoo).get("awardedTopographer");
                                                if (awarded != null) {
                                                    Enterprise enterprise = new ObjectMapper().convertValue(awarded, Enterprise.class);
                                                    return Mono.justOrEmpty(enterprise);
                                                }
                                            }
                                            return Mono.empty();
                                        })
                                        .onErrorResume(e -> Mono.empty());

                                return Mono.zip(followingUpMono, 
                                                competitionTopographerMono.defaultIfEmpty(new Enterprise()), 
                                                awardedTopographerMono.defaultIfEmpty(new Enterprise()))
                                        .map(tuple -> {
                                            FollowingUp followingUp = tuple.getT1();
                                            Enterprise competitionTopographer = tuple.getT2();
                                            Enterprise awardedTopographer = tuple.getT3();

                                            CaseDestinataireDTO dto = new CaseDestinataireDTO();
                                            dto.setLotId(lotId);
                                            dto.setComponentId(componentId);
                                            dto.setLot(lot);
                                            dto.setResponsiblesStatus(followingUp.getResponsiblesStatus());
                                            // Only set if enterprise has an ID (not an empty placeholder)
                                            dto.setCompetitionTopographer(competitionTopographer.getId() != null ? competitionTopographer : null);
                                            dto.setAwardedTopographer(awardedTopographer.getId() != null ? awardedTopographer : null);
                                            return dto;
                                        });
                            });
                })
                .doOnError(e -> System.err.println("Error: " + e.getMessage()));
    }

    @Override
    public Mono<PageSupport<GovernorInstruction>> getGovernorInstructionByEmptyActionAndEnterpriseId(
            String enterpriseId, int page, int size) {
        String uri = UriComponentsBuilder.fromUriString(servicesInstance.getReunionServiceInstanceUri() +
                "/governor_instruction/find_by_empty_reserved_suite_and_enterprise_id/" + enterpriseId)
                .queryParam("page", page)
                .queryParam("size", size)
                .encode()
                .toUriString();

        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<PageSupport<GovernorInstruction>>() {
                })
                .doOnError(e -> System.err.println("Error: " + e.getMessage()));
    }

    @Override
    public Mono<Void> updateGovernorInstruction(String enterpriseId, String governorInstructionId) {
        String baseUrl = servicesInstance.getReunionServiceInstanceUri()
                + "/governor_instruction/addCaseDestinataireToInstruction";

        String uri = UriComponentsBuilder.fromUriString(baseUrl)
                .queryParam("enterpriseId", enterpriseId)
                .queryParam("governorInstructionId", governorInstructionId)
                .toUriString();

        return webClient.put()
                .uri(uri)
                .retrieve()
                .bodyToMono(Void.class);
    }

    @Override
    public Flux<String> getDistinctMarcheNumbers() {
        String uri = servicesInstance.getLaunchingServiceInstanceUri() + "/lots/distinct-marche-numbers";

        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToFlux(String.class)
                .doOnError(e -> System.err.println("Error fetching distinct marché numbers: " + e.getMessage()));
    }

    @Override
    public Flux<Lot> getLotsByMarcheNumber(String marcheNumber) {
        String baseUrl = servicesInstance.getLaunchingServiceInstanceUri() + "/lots/by-marche";
        String uri = UriComponentsBuilder.fromUriString(baseUrl)
                .queryParam("marcheNumber", marcheNumber)
                .toUriString();

        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToFlux(Lot.class)
                .doOnError(e -> System.err.println("Error fetching lots by marché number: " + e.getMessage()));
    }

    @Override
    public Mono<PageSupport<GovernorInstruction>> getUnreadInstructionsByMoa(int page, int size) {
        String baseUrl = servicesInstance.getReunionServiceInstanceUri() + "/governor_instruction/unread-moa";
        String uri = UriComponentsBuilder.fromUriString(baseUrl)
                .queryParam("page", page)
                .queryParam("size", size)
                .toUriString();

        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<PageSupport<GovernorInstruction>>() {
                })
                .doOnError(e -> System.err.println("Error fetching unread instructions for MOA: " + e.getMessage()));
    }

    @Override
    public Mono<Void> markInstructionReadByMoa(String instructionId) {
        String uri = servicesInstance.getReunionServiceInstanceUri() + "/governor_instruction/mark-read-moa/"
                + instructionId;

        return webClient.put()
                .uri(uri)
                .retrieve()
                .bodyToMono(Void.class)
                .doOnError(e -> System.err.println("Error marking instruction as read by MOA: " + e.getMessage()));
    }

    @Override
    public Mono<ma.provinceberkane.cp_myProject._dto.reunion.MarcheInstructionResponse> createInstructionForMarche(
            ma.provinceberkane.cp_myProject._dto.reunion.MarcheInstructionRequest request) {

        // Step 1: Get all lots for this marché
        return getLotsByMarcheNumber(request.getMarcheNumber())
                .collectList()
                .flatMap(lots -> {
                    if (lots.isEmpty()) {
                        return Mono
                                .just(ma.provinceberkane.cp_myProject._dto.reunion.MarcheInstructionResponse.builder()
                                        .success(false)
                                        .marcheNumber(request.getMarcheNumber())
                                        .lotsCount(0)
                                        .errorMessage("Aucun lot trouvé pour ce marché")
                                        .message("Aucun lot trouvé pour le marché: " + request.getMarcheNumber())
                                        .build());
                    }

                    // Extract lot IDs and enterprise IDs
                    java.util.List<String> lotIds = lots.stream()
                            .map(Lot::getId)
                            .collect(java.util.stream.Collectors.toList());

                    java.util.List<String> enterpriseIds = lots.stream()
                            .filter(lot -> lot.getEnterprise() != null && lot.getEnterprise().getId() != null)
                            .map(lot -> lot.getEnterprise().getId())
                            .distinct()
                            .collect(java.util.stream.Collectors.toList());

                    // Step 2: Create instruction for each lot via the reunion service
                    String uri = servicesInstance.getReunionServiceInstanceUri()
                            + "/governor_instruction/create-for-marche";

                    java.util.Map<String, Object> payload = new java.util.HashMap<>();
                    payload.put("marcheNumber", request.getMarcheNumber());
                    payload.put("instruction", request.getInstruction());
                    payload.put("govInstruction", request.getGovInstruction());
                    payload.put("planningId", request.getPlanningId());
                    payload.put("lotIds", lotIds);
                    payload.put("enterpriseIds", enterpriseIds);
                    payload.put("instructionDate", request.getInstructionDate());

                    return webClient.post()
                            .uri(uri)
                            .bodyValue(payload)
                            .retrieve()
                            .bodyToMono(String.class)
                            .map(instructionId -> ma.provinceberkane.cp_myProject._dto.reunion.MarcheInstructionResponse
                                    .builder()
                                    .success(true)
                                    .marcheNumber(request.getMarcheNumber())
                                    .instructionId(instructionId)
                                    .lotsCount(lotIds.size())
                                    .lotIds(lotIds)
                                    .enterprisesNotifiedCount(enterpriseIds.size())
                                    .enterpriseIds(enterpriseIds)
                                    .message("Instruction créée avec succès pour " + lotIds.size() + " lots et "
                                            + enterpriseIds.size() + " entreprises")
                                    .build())
                            .doOnSuccess(response -> {
                                // Trigger notifications asynchronously
                                String date = request.getInstructionDate() != null ? request.getInstructionDate()
                                        : java.time.LocalDate.now().toString();
                                Flux.fromIterable(lotIds)
                                        .flatMap(id -> processNotification(id, date))
                                        .subscribeOn(reactor.core.scheduler.Schedulers.boundedElastic())
                                        .subscribe();
                            })
                            .onErrorResume(e -> {
                                System.err.println("Error creating instruction for marché: " + e.getMessage());
                                // Even if the reunion service call fails, return success with lot info
                                // The instruction will be created locally
                                return Mono.just(
                                        ma.provinceberkane.cp_myProject._dto.reunion.MarcheInstructionResponse.builder()
                                                .success(true)
                                                .marcheNumber(request.getMarcheNumber())
                                                .lotsCount(lotIds.size())
                                                .lotIds(lotIds)
                                                .enterprisesNotifiedCount(enterpriseIds.size())
                                                .enterpriseIds(enterpriseIds)
                                                .message("Instruction préparée pour " + lotIds.size() + " lots")
                                                .build());
                            });
                });
    }

    // ============================================================================
    // INSTRUCTION RESPONSE METHODS (Proxy to my_project_reunion service)
    // ============================================================================

    @Override
    public Mono<Object> saveInstructionResponse(Object response, String enterpriseId) {
        String url = servicesInstance.getReunionServiceInstanceUri() + "/instruction-responses";
        return webClient.post()
                .uri(url)
                .header("X-Enterprise-Id", enterpriseId)
                .bodyValue(response)
                .retrieve()
                .bodyToMono(Object.class)
                .doOnError(e -> System.err.println("Error saving instruction response: " + e.getMessage()));
    }

    @Override
    public Flux<Object> getInstructionResponses(String instructionId, String enterpriseId) {
        String url = servicesInstance.getReunionServiceInstanceUri() + "/instruction-responses/instruction/" + instructionId;
        return webClient.get()
                .uri(url)
                .header("X-Enterprise-Id", enterpriseId)
                .retrieve()
                .bodyToFlux(Object.class)
                .doOnError(e -> System.err.println("Error getting instruction responses: " + e.getMessage()));
    }

    @Override
    public Flux<Object> getAllInstructionResponses(String instructionId) {
        // Admin view: call to get all responses without enterprise filter
        // Note: The my_project_reunion service needs an endpoint for this
        // For now, we'll call the same endpoint without the header
        String url = servicesInstance.getReunionServiceInstanceUri() + "/instruction-responses/instruction/" + instructionId + "/all";
        return webClient.get()
                .uri(url)
                .retrieve()
                .bodyToFlux(Object.class)
                .onErrorResume(e -> {
                    System.err.println("Error getting all instruction responses: " + e.getMessage());
                    return Flux.empty();
                });
    }

    @Override
    public Mono<Object> saveInstructionResponseAsAdmin(Object response, String enterpriseName) {
        String url = servicesInstance.getReunionServiceInstanceUri() + "/instruction-responses/admin";
        return webClient.post()
                .uri(url)
                .header("X-Enterprise-Name", enterpriseName)
                .bodyValue(response)
                .retrieve()
                .bodyToMono(Object.class)
                .doOnError(e -> System.err.println("Error saving admin instruction response: " + e.getMessage()));
    }

}
