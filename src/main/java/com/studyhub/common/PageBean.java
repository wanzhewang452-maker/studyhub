package com.studyhub.common;

import java.util.List;

public record PageBean<T>(List<T> list, long total) {
}
