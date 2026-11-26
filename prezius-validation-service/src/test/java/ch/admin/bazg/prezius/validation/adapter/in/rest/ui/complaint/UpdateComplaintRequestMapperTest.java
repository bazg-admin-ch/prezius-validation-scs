package ch.admin.bazg.prezius.validation.adapter.in.rest.ui.complaint;

import ch.admin.bazg.prezius.common.authorization.AuthorizationInfo;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest(classes = {UpdateComplaintRequestMapperImpl.class})
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
class UpdateComplaintRequestMapperTest {
    
    private final UpdateComplaintRequestMapper mapperUnderTest;

    @Test
    void toResponseDtoList_whenCalled_thenReturnMapped() {
        final var complaintUpdateDto = new ComplaintUpdateDto(
                true, 6, 7, "", BigDecimal.TWO
        );
        final var complaintId = UUID.randomUUID();
        final var authInfo = AuthorizationInfo.createCanAccessAll();

        final var mapped = mapperUnderTest.toInput(complaintUpdateDto, authInfo, complaintId);
        
        assertThat(mapped.complaintId()).isEqualTo(complaintId);
        assertThat(mapped.authorizationInfo()).isEqualTo(authInfo);
        assertThat(mapped.immediateCompliance()).isEqualTo(complaintUpdateDto.immediateCompliance());
        assertThat(mapped.contestedBatchCount()).isEqualTo(complaintUpdateDto.contestedBatchCount());
        assertThat(mapped.contestedPieceCount()).isEqualTo(complaintUpdateDto.contestedPieceCount());
        assertThat(mapped.description()).isEqualTo(complaintUpdateDto.description());
        assertThat(mapped.complaintControlFeeHours()).isEqualTo(complaintUpdateDto.complaintControlFeeHours());
    }

}