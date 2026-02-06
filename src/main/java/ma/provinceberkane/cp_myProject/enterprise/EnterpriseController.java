package ma.provinceberkane.cp_myProject.enterprise;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import ma.provinceberkane.cp_myProject._dto.enterprise.*;
import ma.provinceberkane.cp_myProject._dto.enterprise.enumeration.RequestStatus;
import ma.provinceberkane.cp_myProject._dto.enterprise.enumeration.RequestType;
import ma.provinceberkane.cp_myProject._dto.enterprise.enumeration.TypeDispatch;
import ma.provinceberkane.cp_myProject._dto.launchPhase.support.Lot;
import ma.provinceberkane.cp_myProject._pageable.PageSupport;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


@RestController
@RequestMapping("/api/cp-my-project/enterprise")
@RequiredArgsConstructor
@Tag(name = "enterprise", description = "APIs for managing the enterprise.")
public class EnterpriseController {
    private final  EnterpriseService enterpriseService;

//    @GetMapping("/get-dispatch")
//    public ResponseEntity<Flux<Dispatch>> getDispatch() {
//        return ResponseEntity.ok(enterpriseService.getDispatch());
//    }
//
    @GetMapping("get-all-dispatch-paging-or-by-lot-id-and-type-dispatch")
    public Mono<PageSupport<DispatchWithEnterprise>> getDispatchPaging(
//          @RequestParam(value = "userId", required = false) String userId,
          @RequestParam(value = "lotId", required = false) String lotId,
          @RequestParam(value = "typeDispatch", required = false) TypeDispatch typeDispatch,
          @RequestParam(value = "page", defaultValue = PageSupport.FIRST_PAGE_NUM) int page,
           @RequestParam(value = "size", defaultValue = PageSupport.DEFAULT_PAGE_SIZE) int size ){
//       return enterpriseService.getDispatchPaging(userId,lotId , typeDispatch, page, size);
       return enterpriseService.getDispatchPaging(lotId , typeDispatch, page, size);
    }
//  @GetMapping("get-all-dispatch-paging-by-user-and-type-dispatch")
//    public Mono<PageSupport<Dispatch>> getDispatchPaging(
//          @RequestParam(value = "userId", required = false) String userId,
//          @RequestParam(value = "typeDispatch", required = false) TypeDispatch typeDispatch,
//          @RequestParam(value = "page", defaultValue = PageSupport.FIRST_PAGE_NUM) int page,
//           @RequestParam(value = "size", defaultValue = PageSupport.DEFAULT_PAGE_SIZE) int size ){
//       return enterpriseService.getDispatchPaging(userId,typeDispatch,page, size);
//    }


    @Operation(summary = "Save a dispatch", description = "Create and save a new dispatch.")
    @ApiResponse(responseCode = "201", description = "dispatch saved successfully", content = @Content(schema = @Schema(implementation = Dispatch.class)))
    @PostMapping("save-dispatch")
    public Mono<ResponseEntity<DispatchDto>> saveReference(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "dispatch details", required = true)
            @RequestBody DispatchDto dispatch) {
        return enterpriseService.DispatchSave(dispatch)
                .map(savedDispatch-> ResponseEntity.status(HttpStatus.CREATED).body(savedDispatch));
    }


    @GetMapping("/get-info-dispatch")
    public ResponseEntity<Flux<InfoTypeDispatch>> getCompanyInstruction() {
        return ResponseEntity.ok(enterpriseService.getCompanyInstruction());
    }

    @Operation(summary = "Save an info dispatch", description = "Create and save a new info dispatch.")
    @ApiResponse(responseCode = "201", description = "CompanyInstruction saved successfully", content = @Content(schema = @Schema(implementation = InfoTypeDispatch.class)))
    @PostMapping("save-info-dispatch")
    public Mono<ResponseEntity<InfoTypeDispatch>> saveInfoDispatch(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "info dispatch details", required = true)
            @RequestBody InfoTypeDispatch infoTypeDispatch) {
        return enterpriseService.saveInfoDispatch(infoTypeDispatch)
                .map(savedInfoTypeDispatch -> ResponseEntity.status(HttpStatus.CREATED).body(savedInfoTypeDispatch));
    }

    @GetMapping("/get-work-plan")
    public ResponseEntity<Flux<WorkPlan>> getWorkPlan() {
        return ResponseEntity.ok(enterpriseService.getWorkPlan());
    }

    @Operation(summary = "Save a RequestStatus", description = "Create and save a new RequestStatus.")
    @ApiResponse(responseCode = "201", description = "RequestStatus saved successfully", content = @Content(schema = @Schema(implementation = WorkPlan.class)))
    @PostMapping("save-work-plan")
    public Mono<ResponseEntity<WorkPlan>> WorkPlanSave(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "RequestStatus details", required = true)
            @RequestBody WorkPlan workPlan) {
        return enterpriseService.WorkPlanSave(workPlan)
                .map(savedWorkplan-> ResponseEntity.status(HttpStatus.CREATED).body(savedWorkplan));
    }


//without pagination
//    @GetMapping("get-request-info-by-request-type/{requestType}")
//    public Flux<RequestInfo> getRequestInfoByRequestType(
//            @PathVariable RequestType requestType) {
//        return enterpriseService.getRequestInfoByRequestType(requestType.name());
//    }
//with pagination
    @GetMapping("get-request-info-by-request-type-and-userId/{requestType}/{userId}/{lotId}")
    public Mono<PageSupport<RequestInfoWithDate>> getRequestInfoByRequestTypePaging(
            @PathVariable RequestType requestType,
            @PathVariable String userId,
            @PathVariable String lotId,
            @RequestParam(value = "page", defaultValue = PageSupport.FIRST_PAGE_NUM) int page,
            @RequestParam(value = "size", defaultValue = PageSupport.DEFAULT_PAGE_SIZE) int size ){
        return enterpriseService.getRequestInfoByRequestTypePaging(requestType.name(),userId,lotId , page, size);
    }

    @Operation(summary = "Save a request info", description = "Create and save a new request info.")
    @ApiResponse(responseCode = "201", description = "CompanyInstruction saved successfully", content = @Content(schema = @Schema(implementation = RequestInfo.class)))
    @PostMapping("save-request-info")
    public Mono<ResponseEntity<RequestInfo>> RequestInfoSave(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Request info details", required = true)
            @RequestBody RequestInfo requestInfo) {
        return enterpriseService.RequestInfoSave(requestInfo)
                .map(savedInfoTypeDispatch -> ResponseEntity.status(HttpStatus.CREATED).body(savedInfoTypeDispatch));
    }

    @GetMapping("get-info-dispatch-by-type-dispatch/{typeDispatch}")
    public Flux<InfoTypeDispatch> getInfoTypeDispatchByTypeDispatch(
            @PathVariable TypeDispatch typeDispatch) {
        return enterpriseService.getInfoTypeDispatchByTypeDispatch(typeDispatch.name());
    }

    @GetMapping("get-work-plan-by-lot-id/{lotId}")
    public Flux<WorkPlan> getWorkPlanByLotId(@PathVariable String lotId) {
        return enterpriseService.getWorkPlanByLotId(lotId);
    }

    @GetMapping("/get-work-plan-between-dates/{lotId}")
    public Flux<WorkPlan> getWorkPlanBetweenDates(
            @PathVariable String lotId,
            @RequestParam(name = "startDate") String startDate,
            @RequestParam (name = "endDate") String endDate) {
        return enterpriseService.getWorkPlanBetweenDates(lotId,startDate,endDate);

    }
    @PutMapping("/update-etat-pj/{IdRequestinfo}")
    public Mono<Void> updateEtatPj(
            @PathVariable String IdRequestinfo,
            @RequestBody Pjetat pjetat) {
        return enterpriseService.updateEtatPj(IdRequestinfo,pjetat);

    }
    @PutMapping("/update-dispatch-etat/{idDispatch}")
    public Mono<Void> updateDispatchEtat(
            @PathVariable String idDispatch,
            @RequestBody Etat etat) {
        return enterpriseService.updateDispatchEtat(idDispatch,etat);

    }
//    @PutMapping("/update-status-infos/{IdRequestinfo}")
//    public Mono<Void> updateStatusInfos(
//            @PathVariable String IdRequestinfo,
//            @RequestBody StatusInfo statusInfo) {
//        return enterpriseService.updateStatusInfos(IdRequestinfo,statusInfo);
//
//    }
    @PutMapping("/update-status-infos-and-etat-pj/{IdRequestinfo}")
    public Mono<Void> updateStatusInfosAndEtatPj(
            @PathVariable String IdRequestinfo,
            @RequestBody StatusInfoAndEtatPj statusInfoAndEtatPj) {
        return enterpriseService.updateStatusInfosAndEtatPj(IdRequestinfo,statusInfoAndEtatPj);

    }
    @PutMapping("/update-etat-pj-for-dispatch/{IdDispatch}")
    public Mono<Void> updateEtatPjForDispatch(
            @PathVariable String IdDispatch,
            @RequestBody Pjetat pjetat) {
        return enterpriseService.updateEtatPjForDispatch(IdDispatch,pjetat);

    }

    @Operation(summary = "Get a lot by enterprise Id", description = "Get a lot by enterprise Id")
    @ApiResponse(responseCode = "200", description = "Successful response", content = @Content(schema = @Schema(implementation = Lot.class)))
    @GetMapping("/get-lot-by-enterprise-id")
    public Flux<Lot> getLotByEnterpriseId(@RequestParam(value = "enterpriseId") String enterpriseId) {
        return enterpriseService.getLotByEnterpriseId(enterpriseId);
    }

    @DeleteMapping("delete-request-info-by-id/{id}")
    public Mono<Void> deleteRequestInfoById(
            @Parameter(description = "ID of the request info", required = true)
            @PathVariable String id) {
        return enterpriseService.deleteRequestInfoById(id);
    }
   @GetMapping("/get-all-lot-by-user-id")
    public Mono<PageSupport<Lot>> getAllLotByUserId(
            @RequestParam(name = "user", required = false) String user,
            @Parameter(description = "Page number for pagination", example = "0")
            @RequestParam(name = "page", defaultValue = "0") int page,
            @Parameter(description = "Page size for pagination", example = "10")
            @RequestParam(name = "size", defaultValue = "10") int size) {

            return   enterpriseService.getAllLotByUserId(user, page, size);

    }

    @GetMapping("get-lot-by-id/{id}")
    public Mono<Lot> getLotById(
            @PathVariable String id) {
        return enterpriseService.getLotById(id);
    }

    @GetMapping("get-sum-dispatch-by-type-dispatch")
    public Mono<Integer> getSumDispatchByTypeDispatch(
            @RequestParam(name = "typeDispatch") TypeDispatch typeDispatch,

            @RequestParam String lotId) {
        return enterpriseService.getSumDispatchByTypeDispatch(typeDispatch,lotId );
    }

    @GetMapping("get-request-info-by-request-status")
    public Mono<PageSupport<RequestInfoDto>> getRequestInfoByRequestTypePaging(
            @RequestParam (value = "status") RequestStatus requestStatuses,
            @RequestParam(value = "page", defaultValue = PageSupport.FIRST_PAGE_NUM) int page,
            @RequestParam(value = "size", defaultValue = PageSupport.DEFAULT_PAGE_SIZE) int size ){

        return enterpriseService.getRequestInfoByRequestStatusPaging(requestStatuses, page, size);
    }
    @GetMapping("get-all-request-info")
    public Mono<PageSupport<RequestInfoDto>> getAllRequestInfoByRequestTypePaging(

            @RequestParam(value = "page", defaultValue = PageSupport.FIRST_PAGE_NUM) int page,
            @RequestParam(value = "size", defaultValue = PageSupport.DEFAULT_PAGE_SIZE) int size ){

        return enterpriseService.getAllRequestInfoByRequestTypePaging( page, size);
    }
//       @GetMapping("get-all-request-info")
//    public Mono<PageSupport<RequestInfoWithEntreprise>> getAllRequestInfoByRequestTypePaging(
//
//            @RequestParam(value = "page", defaultValue = PageSupport.FIRST_PAGE_NUM) int page,
//            @RequestParam(value = "size", defaultValue = PageSupport.DEFAULT_PAGE_SIZE) int size ){
//
//        return enterpriseService.getAllRequestInfoByRequestTypePaging( page, size);
//    }

    @GetMapping("get-dispatch-by-pj/{name}")
    public Mono<Dispatch> getDispatchByPj(
            @PathVariable String name) {
        return enterpriseService.getDispatchByPj(name);
    }


//    @GetMapping("get-dispatch-by-num-marche-or-etat-dispatch-or-lot-id")
//    public Mono<PageSupport<DispatchWithLot>> getDispatchByNumMarcheOrEtatDispatchOrLotId(
//            @RequestParam (value = "numMarche", required = false) String numMarche,
//            @RequestParam (value = "typeDispatch", required = false) TypeDispatch typeDispatch,
//            @RequestParam (value = "status", required = false) String lotId,
//            @RequestParam(value = "page", defaultValue = PageSupport.FIRST_PAGE_NUM) int page,
//            @RequestParam(value = "size", defaultValue = PageSupport.DEFAULT_PAGE_SIZE) int size ){
//
//        return enterpriseService.getDispatchByNumMarcheOrEtatDispatchOrLotId(numMarche,typeDispatch,lotId, page, size);
//    }

    @GetMapping("get-dispatch-by-num-marche-or-type-dispatch-or-enterprise-name")
    public Mono<PageSupport<DispatchWithLot>> getDispatchByNumMarcheOrTypeDispatchOrEnterpriseName(
            @RequestParam(value = "numMarche", required = false) String numMarche,
            @RequestParam(value = "typeDispatch", required = false) TypeDispatch typeDispatch,
            @RequestParam(value = "enterpriseName", required = false) String enterpriseName,
            @RequestParam(value = "page", defaultValue = PageSupport.FIRST_PAGE_NUM) int page,
            @RequestParam(value = "size", defaultValue = PageSupport.DEFAULT_PAGE_SIZE) int size) {

        return enterpriseService.getDispatchByNumMarcheOrTypeDispatchOrEnterpriseName(numMarche, typeDispatch, enterpriseName, page, size);
    }


}
