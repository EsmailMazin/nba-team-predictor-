package com.nba.predictor.repository;

import com.nba.predictor.entity.PlayerInjury;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PlayerInjuryRepository extends JpaRepository<PlayerInjury, Long> {
    
    // Find active injuries for a specific team
    @Query("SELECT p FROM PlayerInjury p WHERE p.team = :team AND p.isActive = true")
    List<PlayerInjury> findActiveInjuriesByTeam(@Param("team") String team);
    
    // Find injuries by severity
    @Query("SELECT p FROM PlayerInjury p WHERE p.injurySeverity = :severity AND p.isActive = true")
    List<PlayerInjury> findInjuriesBySeverity(@Param("severity") PlayerInjury.InjurySeverity severity);
    
    // Find recent injuries (last 24 hours)
    @Query("SELECT p FROM PlayerInjury p WHERE p.reportedTime >= :since AND p.isActive = true ORDER BY p.reportedTime DESC")
    List<PlayerInjury> findRecentInjuries(@Param("since") LocalDateTime since);
    
    // Find injuries for multiple teams
    @Query("SELECT p FROM PlayerInjury p WHERE p.team IN :teams AND p.isActive = true")
    List<PlayerInjury> findInjuriesByTeams(@Param("teams") List<String> teams);
    
    // Find injuries with high impact
    @Query("SELECT p FROM PlayerInjury p WHERE p.estimatedImpact >= :minImpact AND p.isActive = true ORDER BY p.estimatedImpact DESC")
    List<PlayerInjury> findHighImpactInjuries(@Param("minImpact") Double minImpact);
}
