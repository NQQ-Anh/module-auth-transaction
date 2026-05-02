package com.example.demo.modules.auth.repository;

import java.util.List;
import java.util.Optional;

import com.example.demo.modules.auth.entity.User;
import com.example.demo.modules.auth.repository.projection.GlobalUserProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findByEmailAndPassword(String email, String password);

    Optional<User> findByPhone(String phone);

    boolean existsByEmailAndIdNot(String email, Long id);

    boolean existsByPhoneAndIdNot(String phone, Long id);

    @Query(value = """
        SELECT
            user_id AS userId,
            name AS name,
            email AS email,
            phone AS phone,
            role AS role,
            MaCN AS maCn
        FROM V_Global_User
        WHERE email = :email AND password = :password
        """, nativeQuery = true)
    Optional<GlobalUserProjection> loginOnGlobalView(@Param("email") String email, @Param("password") String password);

    @Query(value = """
        SELECT
            user_id AS userId,
            name AS name,
            email AS email,
            phone AS phone,
            role AS role,
            MaCN AS maCn
        FROM V_Global_User
        """, nativeQuery = true)
    List<GlobalUserProjection> findAllOnGlobalView();

    @Query(value = """
        SELECT
            user_id AS userId,
            name AS name,
            email AS email,
            phone AS phone,
            role AS role,
            MaCN AS maCn
        FROM V_Global_User
        WHERE MaCN = :maCn
        """, nativeQuery = true)
    List<GlobalUserProjection> findAllByBranchOnGlobalView(@Param("maCn") String maCn);
}
