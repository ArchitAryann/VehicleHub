package com.vehiclehub.service;

import com.vehiclehub.dto.review.ReviewRequest;
import com.vehiclehub.dto.review.ReviewResponse;
import com.vehiclehub.exception.BadRequestException;
import com.vehiclehub.exception.ConflictException;
import com.vehiclehub.exception.ForbiddenException;
import com.vehiclehub.exception.ResourceNotFoundException;
import com.vehiclehub.model.Booking;
import com.vehiclehub.model.Review;
import com.vehiclehub.model.enums.BookingStatus;
import com.vehiclehub.repository.BookingRepository;
import com.vehiclehub.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final BookingRepository bookingRepository;

    public ReviewService(ReviewRepository reviewRepository, BookingRepository bookingRepository) {
        this.reviewRepository = reviewRepository;
        this.bookingRepository = bookingRepository;
    }

    @Transactional
    public ReviewResponse submitReview(Long customerId, ReviewRequest request) {
        Booking booking = bookingRepository.findDetailedById(request.bookingId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found."));

        if (!booking.getCustomer().getId().equals(customerId)) {
            throw new ForbiddenException("You can only review your own bookings.");
        }
        if (booking.getStatus() != BookingStatus.COMPLETED && booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new BadRequestException("Only confirmed or completed bookings can be reviewed.");
        }
        if (reviewRepository.existsByBookingId(booking.getId())) {
            throw new ConflictException("You have already submitted a review for this booking.");
        }

        Review review = new Review();
        review.setBooking(booking);
        review.setCustomer(booking.getCustomer());
        review.setVehicle(booking.getVehicle());
        review.setRating(request.rating());
        review.setTitle(request.title().trim());
        review.setComment(request.comment().trim());

        return ReviewResponse.from(reviewRepository.save(review));
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getReviewsForVehicle(Long vehicleId) {
        return reviewRepository.findByVehicleIdDetailed(vehicleId).stream()
                .map(ReviewResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getMyReviews(Long customerId) {
        return reviewRepository.findByCustomerIdDetailed(customerId).stream()
                .map(ReviewResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getAllReviews() {
        return reviewRepository.findAllDetailed().stream()
                .map(ReviewResponse::from)
                .toList();
    }

    @Transactional
    public void deleteReview(Long reviewId) {
        if (!reviewRepository.existsById(reviewId)) {
            throw new ResourceNotFoundException("Review not found.");
        }
        reviewRepository.deleteById(reviewId);
    }
}
