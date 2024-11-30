package isep.tabdd.ecommerce.item.controller;

import isep.tabdd.ecommerce.item.domain.item.ReviewDomain;
import isep.tabdd.ecommerce.item.services.ReviewService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/reviews")
public class ReviewsController {

    private final ReviewService reviewService;

    public ReviewsController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<List<ReviewDomain>> getAllReviewsByProductId(@PathVariable String productId) {
        List<ReviewDomain> reviews = reviewService.getAllByProductId(productId);
        System.out.println(reviews);
        return new ResponseEntity<>(reviews, HttpStatus.OK);
    }

    @GetMapping("/service/{serviceId}")
    public ResponseEntity<List<ReviewDomain>> getAllReviewsByServiceId(@PathVariable String serviceId) {
        List<ReviewDomain> reviews = reviewService.getAllByServiceId(serviceId);
        return new ResponseEntity<>(reviews, HttpStatus.OK);
    }
}
