package ma.provinceberkane.cp_myProject._tools;

import lombok.RequiredArgsConstructor;
import ma.provinceberkane.cp_myProject._exception.ServiceUnavailableException;
import org.springframework.cloud.client.discovery.ReactiveDiscoveryClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor

public class ServicesInstance {
    private final ReactiveDiscoveryClient reactiveDiscoveryClient;

    public String getPlaningProgrammingServiceInstanceUri() {
        try {
            return this.reactiveDiscoveryClient.getInstances("s-my-project-planing-programming-phase").next()
                    .map(serviceInstance -> "http://" + serviceInstance.getHost() + ":" + serviceInstance.getPort()
                            + "/api/s-planning-programming-phase")
                    .switchIfEmpty(Mono.error(new ServiceUnavailableException("s-my-project-planing-programming-phase")))
                    .toFuture().get();
        } catch (ServiceUnavailableException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceUnavailableException("s-my-project-planing-programming-phase", e);
        }
    }

    public String getLaunchingServiceInstanceUri() {
        try {
            return this.reactiveDiscoveryClient.getInstances("s-my-project-launching-phase").next()
                    .map(serviceInstance -> "http://" + serviceInstance.getHost() + ":" + serviceInstance.getPort()
                            + "/api/s-launching-phase")
                    .switchIfEmpty(Mono.error(new ServiceUnavailableException("s-my-project-launching-phase"))).toFuture().get();
        } catch (ServiceUnavailableException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceUnavailableException("s-my-project-launching-phase", e);
        }
    }

    public String getFollowingUpPhaseServiceInstanceUri() {
        try {
            return this.reactiveDiscoveryClient.getInstances("s-my-project-following-up-phase").next()
                    .map(serviceInstance -> "http://" + serviceInstance.getHost() + ":" + serviceInstance.getPort()
                            + "/api/s-following-up-phase")

                    .switchIfEmpty(Mono.error(new ServiceUnavailableException("s-my-project-following-up-phase"))).toFuture().get();
        } catch (ServiceUnavailableException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceUnavailableException("s-my-project-following-up-phase", e);
        }
    }

    public String getReunionServiceInstanceUri() {
        try {
            return this.reactiveDiscoveryClient.getInstances("s-my-project-reunion").next()
                    .map(serviceInstance -> "http://" + serviceInstance.getHost() + ":" + serviceInstance.getPort()
                            + "/api/meeting")

                    .switchIfEmpty(Mono.error(new ServiceUnavailableException("s-my-project-reunion"))).toFuture().get();
        } catch (ServiceUnavailableException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceUnavailableException("s-my-project-reunion", e);
        }
    }

    public String getEnterpriseServiceInstanceUri() {
        try {
            return this.reactiveDiscoveryClient.getInstances("s-my-project-enterprise").next()
                    .map(serviceInstance -> "http://" + serviceInstance.getHost() + ":" + serviceInstance.getPort()
                            + "/api/s-enterprise")

                    .switchIfEmpty(Mono.error(new ServiceUnavailableException("s-my-project-enterprise"))).toFuture()
                    .get();
        } catch (ServiceUnavailableException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceUnavailableException("s-my-project-enterprise", e);
        }
    }

    // public String getFileServiceInstanceUri() {
    // try {
    // return this.reactiveDiscoveryClient.getInstances("s-file").next()
    // .map(serviceInstance -> "http://" + serviceInstance.getHost() + ":" +
    // serviceInstance.getPort()
    // + "/api/file")

    // .switchIfEmpty(Mono.error(new RuntimeException("File Service not
    // found"))).toFuture()
    // .get();
    // } catch (Exception e) {
    // throw new RuntimeException("File Service not found");
    // }
    // }

    public String getCommonServiceInstanceUri() {
        try {
            return this.reactiveDiscoveryClient.getInstances("s-my-project-common").next()
                    .map(serviceInstance -> "http://" + serviceInstance.getHost() + ":" + serviceInstance.getPort()
                            + "/api/s-my-project-common")

                    .switchIfEmpty(Mono.error(new ServiceUnavailableException("s-my-project-common"))).toFuture().get();
        } catch (ServiceUnavailableException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceUnavailableException("s-my-project-common", e);
        }
    }

    public String getStudyServiceInstanceUri() {
        try {
            return this.reactiveDiscoveryClient.getInstances("s-study").next()
                    .map(serviceInstance -> "http://" + serviceInstance.getHost() + ":" + serviceInstance.getPort()
                            + "/api/study-phases")
                    .switchIfEmpty(Mono.error(new ServiceUnavailableException("s-study"))).toFuture().get();
        } catch (ServiceUnavailableException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceUnavailableException("s-study", e);
        }
    }

}
