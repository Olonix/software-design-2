package com.example.rateprovider.api;

import com.example.rateprovider.service.ProviderRequestService;
import com.example.rateprovider.web.ClientNameResolver;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;


@RestController
public class RateController {

    private final ProviderRequestService requestService;
    private final ClientNameResolver clientNameResolver;

    public RateController(ProviderRequestService requestService,
                          ClientNameResolver clientNameResolver) {
        this.requestService = requestService;
        this.clientNameResolver = clientNameResolver;
    }

    @GetMapping("${provider.endpoint-path:/api/rate}")
    public RateResponse currentRate(HttpServletRequest request) {
        String clientName = clientNameResolver.resolve(request);
        return RateResponse.from(requestService.loadRate(clientName));
    }
}
