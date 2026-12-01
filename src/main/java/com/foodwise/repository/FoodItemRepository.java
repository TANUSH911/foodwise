package com.foodwise.repository;

import com.foodwise.entity.FoodItem;
import com.foodwise.entity.ItemStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * SQL access for {@code food_item}. Spring Data writes the SQL for the
 * derived method names; @Query methods are JPQL that Hibernate turns into SQL.
 */
public interface FoodItemRepository extends JpaRepository<FoodItem, Long> {

    List<FoodItem> findByStatusOrderByExpiryDateAsc(ItemStatus status);

    /** Items expiring on or before {@code date} (includes already expired ones). */
    List<FoodItem> findByStatusAndExpiryDateLessThanEqual(ItemStatus status, LocalDate date);

    long countByStatus(ItemStatus status);

    long countByStatusAndStatusDateGreaterThanEqual(ItemStatus status, LocalDate from);

    @Query("select sum(f.price) from FoodItem f where f.status = :status and f.statusDate >= :from")
    BigDecimal sumPriceByStatusSince(@Param("status") ItemStatus status, @Param("from") LocalDate from);

    /** Wasted items and cost per month from the SQL view v_monthly_waste (V5), from {@code fromYearMonth} (e.g. 202606) on. */
    @Query(value = """
            SELECT waste_year, waste_month, items_wasted, money_wasted
            FROM v_monthly_waste
            WHERE waste_year * 100 + waste_month >= :fromYearMonth
            ORDER BY waste_year, waste_month
            """, nativeQuery = true)
    List<MonthlyWaste> monthlyWaste(@Param("fromYearMonth") int fromYearMonth);

    @Query("""
            select new com.foodwise.repository.CategoryWaste(f.category, count(f), sum(f.price))
            from FoodItem f
            where f.status = :status and f.statusDate >= :from
            group by f.category
            order by count(f) desc
            """)
    List<CategoryWaste> categoryTotals(@Param("status") ItemStatus status, @Param("from") LocalDate from);
}
