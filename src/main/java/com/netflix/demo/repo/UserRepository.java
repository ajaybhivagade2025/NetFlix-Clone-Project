package com.netflix.demo.repo;

import com.netflix.demo.entity.User;
import com.netflix.demo.entity.Video;
import com.netflix.demo.enums.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User>findByEmail(String email);
    boolean existsByEmail(String email);
    Optional<User> findByVerificationToken(String verificationToken);
    Optional<User> findByPasswordResetToken(String token);
   long countByRoleAndActive(Role role,boolean active);

   @Query(
           "SELECT u FROM User u WHERE "
           + "LOWER(u.fullName)LIKE LOWER(CONCAT('%',:search,'%'))OR "
           +"LOWER(u.email)LIKE LOWER(CONCAT('%',:search,'%'))")
    Page<User> searchUsers(String search, Pageable pageable);

    long countByRole(Role role);

    @Query("SELECT v.id FROM User u JOIN u.watchList v WHERE u.email=:email AND v.id IN :videoIds")
    Set<Long> findWatchlistVideoIds(@Param("email") String email,@Param("videoIds") List<Long> videosIds);

    @Query("""
       SELECT v
       FROM User u
       JOIN u.watchList v
       WHERE u.id = :userId
       AND v.published = true
       AND (
            LOWER(v.title) LIKE LOWER(CONCAT('%', :search, '%'))
            OR LOWER(v.description) LIKE LOWER(CONCAT('%', :search, '%'))
       )
       """)
    Page<Video> searchWatchlistUserId(
            @Param("userId") Long userId,
            @Param("search") String search,
            Pageable pageable
    );
/*Query(
        "SELECT v FROM User u JOIN u.watchlist v " +
                "WHERE u.id=:userId AND v.published =true AND ("  +
                "LOWER(v.title)LIKE LOWER(CONCAT('%',:search,'%'))OR " +
                "LOWER(v.description)LIKE LOWER(CONCAT('%',:search,'%'))")
    Page<Video> searchWatchlistUserId(Long id, String trim, Pageable pageable);
*/

//@Query("SELECT V FROM User u JOIN u.watchList WHERE u.id=:userId AND v.published=true")
//    Page<Video> findWatchListByUserId(@Param("userId")Long id, Pageable pageable);

    @Query("""
       SELECT v
       FROM User u
       JOIN u.watchList v
       WHERE u.id = :userId
       AND v.published = true
       """)
    Page<Video> findWatchListByUserId(
            @Param("userId") Long userId,
            Pageable pageable
    );

    boolean existsByRole(Role role);

  /*  @Query("""
       SELECT v
       FROM User u
       JOIN u.watchList v
       WHERE u.id = :userId
       """)
    Page<Video> findWatchListByUserId(
            @Param("userId") Long userId,
            Pageable pageable
    );
*/




}
