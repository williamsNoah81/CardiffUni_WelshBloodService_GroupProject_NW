package uk.ac.cf.spring.wbs.wbs_groupproject_team9.hospitalDirectory;

import javafx.beans.binding.When;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class HdServiceTests {

    @Mock
    private HdRepository hdRepo;

    @InjectMocks
    private HdServiceImpl hdService;

    @Test
    void getAllHospitalsShouldReturnListOfHospitalDtos() {

        // setting up dtos and repository output
        HdDTO dto1 = mock("Hospital A");
        HdDTO dto2 = mock("Hospital B");
        List<HdDTO> hospitalList = Arrays.asList(dto1, dto2);

        // mocking the repository call
        when(hdRepo.findAllAsDto()).thenReturn(hospitalList);

        // running the method under test
        List<HdDTO> result = hdService.getAllHospitals();

        // check the result is not empty
        assert !result.isEmpty();
        // check the result size matches the repository output
        assert result.size() == 2;
        // check the result matches the repository output
        assertEquals(hospitalList, result, "The result should match the repository output");

        // check the repository was called exactly once
        verify(hdRepo, times(1)).findAllAsDto();

    }

    @Test
    void attemptToReturnListOfHospitalsWhenEmpty() {
        when(hdRepo.findAllAsDto()).thenReturn(List.of());
        List<HdDTO> result = hdService.getAllHospitals();
        assert result.isEmpty();
    }

}
