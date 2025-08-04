package com.example.ecommercewithjpa.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.ecommercewithjpa.Model.User;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {


}
