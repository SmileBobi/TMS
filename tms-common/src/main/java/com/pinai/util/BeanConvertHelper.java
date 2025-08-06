package com.pinai.util;

import com.github.dozermapper.core.Mapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * @title: 对象拷贝
 * @author: pinai
 */

@Slf4j
@Component
public class BeanConvertHelper {

    @Resource
    private Mapper mapper;


    public <T> T convert(Object source, Class<T> destinationClass) {
        if (source == null) {
            return null;
        }

        return mapper.map(source, destinationClass);
    }

    public <T> List<T> convertList(List sources, Class<T> destinationClass) {
        List<T> list = new ArrayList<>();
        if (sources == null || sources.size() == 0) {
            return list;
        }

        for (Object source : sources) {
            list.add(mapper.map(source, destinationClass));
        }
        return list;
    }

}
