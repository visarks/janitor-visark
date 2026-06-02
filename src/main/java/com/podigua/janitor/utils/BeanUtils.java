package com.podigua.janitor.utils;

import com.fasterxml.jackson.annotation.JsonInclude;
import tools.jackson.core.json.JsonReadFeature;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.MappingIterator;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.cfg.EnumFeature;
import tools.jackson.databind.json.JsonMapper;

import java.io.FileInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class BeanUtils {
    private static final ObjectMapper MAPPER = JsonMapper.builder()
            .changeDefaultPropertyInclusion(incl ->
                    incl.withValueInclusion(JsonInclude.Include.NON_NULL))
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .configure(EnumFeature.READ_UNKNOWN_ENUM_VALUES_AS_NULL, true)
            .enable(JsonReadFeature.ALLOW_UNESCAPED_CONTROL_CHARS)
            .build();

    /**
     * 格式化
     *
     * @param value 价值
     * @return {@link String }
     */
    public static String pretty(Object value) {
        return MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(value);
    }

    public static <T> T convertValue(Object object, Class<T> clazz) {
        if (object == null) {
            return null;
        }
        return MAPPER.convertValue(object, clazz);
    }

    public static <T> List<T> readValues(String value, TypeReference<T> reference) {
        if (value == null) {
            return null;
        }
        try (MappingIterator<T> iterator = MAPPER.reader().forType(reference).readValues(value)) {
            List<T> result = new ArrayList<>();
            while (iterator.hasNext()) {
                result.add(iterator.next());
            }
            return result;
        }
    }

    /**
     * 读取值
     *
     * @param stream    价值
     * @param reference 参考
     * @return {@link T}
     */
    public static <T> List<T> readValues(InputStream stream, TypeReference<T> reference) {
        try (MappingIterator<T> iterator = MAPPER.reader().forType(reference).readValues(stream)) {
            List<T> result = new ArrayList<>();
            while (iterator.hasNext()) {
                result.add(iterator.next());
            }
            return result;
        }
    }

    public static <T> T readValue(FileInputStream stream, TypeReference<T> reference) {
        return MAPPER.readValue(stream, reference);
    }
}
