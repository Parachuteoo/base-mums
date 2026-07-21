package com.base.mums.data.infrastructure.gateway;

import com.base.mums.data.domain.dashboard.DashboardGateway.OccupancyItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardGatewayImplTest {

    @Mock
    private JdbcTemplate ticketingJdbcTemplate;
    @Mock
    private JdbcTemplate verificationJdbcTemplate;
    @Mock
    private JdbcTemplate exhibitionJdbcTemplate;
    @Mock
    private JdbcTemplate reservationJdbcTemplate;

    private DashboardGatewayImpl gateway;

    @BeforeEach
    void setUp() {
        gateway = new DashboardGatewayImpl(
                ticketingJdbcTemplate,
                verificationJdbcTemplate,
                exhibitionJdbcTemplate,
                reservationJdbcTemplate);
    }

    @Test
    void occupancyReadsFromExhibitionDatabaseInsteadOfTicketingDatabase() {
        when(exhibitionJdbcTemplate.queryForList(contains("FROM exhibition WHERE")))
                .thenReturn(List.of(Map.of(
                        "exhibition_id", 1L,
                        "exhibition_name", "东方美学展",
                        "venue", "澄怀厅")));
        when(reservationJdbcTemplate.queryForList(contains("FROM exhibition_time_slot")))
                .thenReturn(List.of(Map.of(
                        "exhibition_id", 1L,
                        "current_count", 18,
                        "max_count", 100)));

        List<OccupancyItem> items = gateway.getOccupancyNow();

        assertThat(items).singleElement().satisfies(item -> {
            assertThat(item.getExhibitionId()).isEqualTo(1L);
            assertThat(item.getCurrent()).isEqualTo(18);
            assertThat(item.getMax()).isEqualTo(100);
        });
        verify(exhibitionJdbcTemplate).queryForList(contains("FROM exhibition WHERE"));
        verify(reservationJdbcTemplate).queryForList(contains("FROM exhibition_time_slot"));
        verifyNoInteractions(ticketingJdbcTemplate, verificationJdbcTemplate);
    }
}
