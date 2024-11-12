package isep.tabdd.ecommerce.item.services;

import isep.tabdd.ecommerce.item.domain.item.ReviewDomain;
import isep.tabdd.ecommerce.item.repositories.items.ReviewRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;

    public ReviewService(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    public List<ReviewDomain> getAllByProductId(String productId) {
        return reviewRepository.getAllReviewsByProductId(productId);
    }

    public List<ReviewDomain> getAllByServiceId(String productId) {
        return reviewRepository.getAllReviewsByServiceId(productId);
    }
}
