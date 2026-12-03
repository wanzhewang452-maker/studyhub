package com.studyhub;

import com.studyhub.dto.TaskUpdateDTO;
import com.studyhub.exception.BusinessException;
import com.studyhub.mapper.TaskMapper;
import com.studyhub.service.impl.TaskServiceImpl;
import jakarta.validation.Validation;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.Configuration;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TaskOperationsTest {
    @Test
    void updateAndCompletionAreScopedToUserAndRunOnce() {
        TaskMapper mapper = mock(TaskMapper.class);
        TaskServiceImpl service = new TaskServiceImpl();
        ReflectionTestUtils.setField(service, "taskMapper", mapper);
        TaskUpdateDTO dto = new TaskUpdateDTO();
        dto.setTitle("  新标题  ");
        dto.setDone(true);
        when(mapper.updateTask(7, 3, "新标题", true)).thenReturn(1);
        service.updateTask(7, 3, dto);
        verify(mapper, times(1)).updateTask(7, 3, "新标题", true);
        dto.setTitle(null);
        when(mapper.updateTask(7, 3, null, true)).thenReturn(1);
        service.updateTask(7, 3, dto);
        verify(mapper).updateTask(7, 3, null, true);
    }

    @Test
    void missingOrOtherUsersTasksReturn404AndUnchangedUpdateSucceeds() {
        TaskMapper mapper = mock(TaskMapper.class);
        TaskServiceImpl service = new TaskServiceImpl();
        ReflectionTestUtils.setField(service, "taskMapper", mapper);
        TaskUpdateDTO dto = new TaskUpdateDTO();
        dto.setDone(true);
        assertEquals(404, assertThrows(BusinessException.class, () -> service.updateTask(7, 3, dto)).getCode());
        assertEquals(404, assertThrows(BusinessException.class, () -> service.delete(7, 3)).getCode());
        when(mapper.countOwnedTask(7, 3)).thenReturn(1);
        assertDoesNotThrow(() -> service.updateTask(7, 3, dto));
        when(mapper.delete(7, 3)).thenReturn(1);
        assertDoesNotThrow(() -> service.delete(7, 3));
        assertEquals(401, assertThrows(BusinessException.class, () -> service.delete(null, 3)).getCode());
        assertEquals(400, assertThrows(BusinessException.class, () -> service.delete(7, 0)).getCode());
    }

    @Test
    void validatesUpdateBody() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            TaskUpdateDTO dto = new TaskUpdateDTO();
            assertFalse(validator.validate(dto).isEmpty());
            dto.setTitle("   ");
            assertFalse(validator.validate(dto).isEmpty());
            dto.setTitle("x".repeat(201));
            assertFalse(validator.validate(dto).isEmpty());
            dto.setTitle(null);
            dto.setDone(false);
            assertTrue(validator.validate(dto).isEmpty());
        }
    }

    @Test
    void mutationSqlAlwaysIncludesOwnerAndOnlyUpdatesProvidedFields() throws Exception {
        Configuration configuration = new Configuration();
        configuration.addMapper(TaskMapper.class);
        try (var input = Resources.getResourceAsStream("mapper/TaskMapper.xml")) {
            new XMLMapperBuilder(input, configuration, "mapper/TaskMapper.xml", configuration.getSqlFragments()).parse();
        }
        Map<String, Object> params = new HashMap<>();
        params.put("id", 3);
        params.put("userId", 7);
        params.put("title", null);
        params.put("done", true);
        String update = configuration.getMappedStatement("com.studyhub.mapper.TaskMapper.updateTask")
                .getBoundSql(params).getSql().replaceAll("\\s+", " ");
        assertTrue(update.contains("done = ?"));
        assertFalse(update.contains("title = ?"));
        assertTrue(update.contains("WHERE id = ? AND user_id = ?"));
        String delete = configuration.getMappedStatement("com.studyhub.mapper.TaskMapper.delete")
                .getBoundSql(params).getSql().replaceAll("\\s+", " ");
        assertTrue(delete.contains("WHERE id = ? AND user_id = ?"));
    }
}
