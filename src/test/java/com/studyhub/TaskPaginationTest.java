package com.studyhub;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.studyhub.common.PageBean;
import com.studyhub.dto.TaskPageQueryDTO;
import com.studyhub.exception.BusinessException;
import com.studyhub.mapper.TaskMapper;
import com.studyhub.service.impl.TaskServiceImpl;
import com.studyhub.vo.TaskVO;
import jakarta.validation.Validation;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.io.Resources;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TaskPaginationTest {
    @AfterEach
    void clearPage() {
        PageHelper.clearPage();
    }

    @Test
    void serviceReturnsMapperResultsAndTotal() {
        TaskMapper mapper = mock(TaskMapper.class);
        TaskServiceImpl service = new TaskServiceImpl();
        ReflectionTestUtils.setField(service, "taskMapper", mapper);
        TaskVO task = new TaskVO();
        task.setId(9);
        Page<TaskVO> data = new Page<>(2, 1);
        data.add(task);
        data.setTotal(3);
        when(mapper.page(42, false, null)).thenReturn(data);

        PageBean<TaskVO> result = service.page(42, new TaskPageQueryDTO(2, 1, false, null));

        assertEquals(3, result.total());
        assertEquals(9, result.list().get(0).getId());
        verify(mapper).page(42, false, null);
    }

    @Test
    void rejectsMissingIdentityAndInvalidPagination() {
        TaskServiceImpl service = new TaskServiceImpl();
        assertThrows(BusinessException.class, () -> service.page(null, new TaskPageQueryDTO()));
        try (var validatorFactory = Validation.buildDefaultValidatorFactory()) {
            var validator = validatorFactory.getValidator();
            assertTrue(validator.validate(new TaskPageQueryDTO(0, 101, null, null)).size() >= 2);
            assertTrue(validator.validate(new TaskPageQueryDTO()).isEmpty());
        }
    }

    @Test
    void sqlAlwaysScopesToUserAndFiltersOnlyWhenRequested() throws Exception {
        Configuration configuration = new Configuration();
        configuration.addMapper(TaskMapper.class);
        try (var input = Resources.getResourceAsStream("mapper/TaskMapper.xml")) {
            new XMLMapperBuilder(input, configuration, "mapper/TaskMapper.xml", configuration.getSqlFragments()).parse();
        }
        var statement = configuration.getMappedStatement("com.studyhub.mapper.TaskMapper.page");
        Map<String, Object> params = new HashMap<>();
        params.put("userId", 42);
        params.put("done", null);
        params.put("title", null);
        String all = statement.getBoundSql(params).getSql().replaceAll("\\s+", " ");
        assertTrue(all.contains("WHERE user_id = ?"));
        assertFalse(all.contains("AND done = ?"));
        params.put("done", false);
        String filtered = statement.getBoundSql(params).getSql().replaceAll("\\s+", " ");
        assertTrue(filtered.contains("AND done = ?"));
        assertTrue(filtered.contains("ORDER BY id DESC"));
        assertFalse(filtered.contains("AND title LIKE"));
        params.put("title", "学习");
        String withTitle = statement.getBoundSql(params).getSql().replaceAll("\\s+", " ");
        assertTrue(withTitle.contains("AND title LIKE"));
        assertTrue(withTitle.indexOf("AND title LIKE") < withTitle.indexOf("ORDER BY"));
    }
}

