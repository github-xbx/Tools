package org.tools.mcp.build.tool.specification;

import org.springframework.beans.factory.BeanNameAware;
import org.springframework.lang.NonNull;

public abstract class AbstractToolSpecification implements ToolSpecification, BeanNameAware {


    private String beanName;

    @Override
    public void setBeanName(@NonNull String name) {
        this.beanName = name; // Spring 会自动注入当前的 bean 名称
    }


    @Override
    public String getClassName() {
        return beanName;
    }
}
