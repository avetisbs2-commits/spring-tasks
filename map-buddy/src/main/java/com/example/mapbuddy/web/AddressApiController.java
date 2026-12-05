package com.example.mapbuddy.web;

import com.example.mapbuddy.dto.ReverseResponse;
import com.example.mapbuddy.dto.SearchResponse;
import com.example.mapbuddy.service.AddressService;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * JSON API of our application. The page's JavaScript calls only these endpoints;
 * the browser never calls the Geoapify geocoding API itself.
 *
 *   GET /api/search?text=Republic Square, Yerevan
 *   GET /api/reverse?latitude=40.1811&longitude=44.5136
 *
 * Errors -> ApiExceptionHandler.
 *
 * PROVIDED CODE - students do not need to change it.
 */
@RestController
@RequestMapping("/api")
public class AddressApiController {

    private final AddressService addressService;

    public AddressApiController(AddressService addressService) {
        this.addressService = addressService;
    }

    /** No match -> 200 with results [] and a friendly message. */
    @GetMapping("/search")
    public SearchResponse search(
            @RequestParam
            @NotBlank(message = "Enter an address")
            @Size(min = 2, max = 200, message = "Address must have 2 to 200 characters")
            String text) {
        return addressService.search(text);
    }

    /** No address at this point -> 200 with found=false and "No address found". */
    @GetMapping("/reverse")
    public ReverseResponse reverse(
            @RequestParam
            @DecimalMin(value = "-90", message = "Latitude must be between -90 and 90")
            @DecimalMax(value = "90", message = "Latitude must be between -90 and 90")
            double latitude,
            @RequestParam
            @DecimalMin(value = "-180", message = "Longitude must be between -180 and 180")
            @DecimalMax(value = "180", message = "Longitude must be between -180 and 180")
            double longitude) {
        return addressService.reverse(latitude, longitude);
    }
}
