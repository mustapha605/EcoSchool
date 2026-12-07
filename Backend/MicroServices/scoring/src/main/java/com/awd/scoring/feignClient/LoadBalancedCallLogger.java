package com.awd.scoring.feignClient;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.loadbalancer.CompletionContext;
import org.springframework.cloud.client.loadbalancer.LoadBalancerLifecycle;
import org.springframework.cloud.client.loadbalancer.Request;
import org.springframework.cloud.client.loadbalancer.Response;
import org.springframework.stereotype.Component;

/**
 * The Feign logs only show the logical name (http://CHALLENGE-SERVICE/...).
 * This hook of Spring Cloud LoadBalancer logs the instance really chosen for each Feign call,
 * to see the load balancing between several MS2 instances (e.g. ports 8082 and 8092).
 */
@Component
public class LoadBalancedCallLogger implements LoadBalancerLifecycle<Object, Object, ServiceInstance> {

    private static final Logger log = LoggerFactory.getLogger(LoadBalancedCallLogger.class);

    @Override
    public void onStart(Request<Object> request) {
        // nothing to log before the instance is chosen
    }

    @Override
    public void onStartRequest(Request<Object> request, Response<ServiceInstance> lbResponse) {
        if (lbResponse != null && lbResponse.hasServer()) {
            ServiceInstance instance = lbResponse.getServer();
            log.info("LoadBalancer chose {} -> {}:{} (instance {})", instance.getServiceId(),
                    instance.getHost(), instance.getPort(), instance.getInstanceId());
        }
    }

    @Override
    public void onComplete(CompletionContext<Object, ServiceInstance, Object> completionContext) {
        // the Feign logger already prints the status and the duration
    }
}
