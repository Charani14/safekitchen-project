package com.safekitchen.repository;

import com.safekitchen.model.Role;
import com.safekitchen.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

	Optional<User> findByEmail(String email);

	boolean existsByEmail(String email);

	boolean existsByHotelId(Long hotelId);

	List<User> findByHotelId(Long hotelId);

	List<User> findByHotelIdAndRole(Long hotelId, Role role);

	@Modifying
	@Query("delete from User u where u.hotel.id = :hid") // delte qry
	int deleteForHotel(@Param("hid") Long hotelId);
}
