package com.studyhub.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class TaskUpdateDTO {
    @Size(max = 200, message = "任务标题不能超过200个字符")
    private String title;

    private Boolean done;

    @AssertTrue(message = "任务标题不能为空")
    public boolean isTitleValid() {
        return title == null || !title.isBlank();
    }

    @AssertTrue(message = "请提供要修改的标题或完成状态")
    public boolean isUpdatePresent() {
        return title != null || done != null;
    }
}
