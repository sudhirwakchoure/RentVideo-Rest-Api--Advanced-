package com.rentvideo.rental;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class RentalController {

    private final RentalService rentalService;

    public RentalController(RentalService rentalService) {
        this.rentalService = rentalService;
    }

    @PostMapping("/videos/{videoId}/rent")
    RentalResponse rent(@PathVariable Long videoId, Authentication authentication) {
        return rentalService.rent(authentication.getName(), videoId);
    }

    @PostMapping({"/videos/{videoId}/return", "/books/{videoId}/return"})
    RentalResponse returnVideo(@PathVariable Long videoId, Authentication authentication) {
        return rentalService.returnVideo(authentication.getName(), videoId);
    }

    @GetMapping("/rentals")
    List<RentalResponse> list(@RequestParam(defaultValue = "false") boolean activeOnly,
                              Authentication authentication) {
        return rentalService.listForUser(authentication.getName(), activeOnly);
    }
}
