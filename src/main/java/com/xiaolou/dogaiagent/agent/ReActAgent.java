package com.xiaolou.dogaiagent.agent;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

/**
 * ReAct代理抽象类
 * 实现思考-行动的循环模式
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Slf4j
public abstract class ReActAgent extends BaseAgent {

    public abstract boolean think();

    public abstract String act();

    @Override
    public String step() {
        try{
        //先思考
        boolean shouldAct = think();
        if(!shouldAct){
            return "思考完成-无需行动";
        }
        //再行动
        return act();
        }catch (Exception e){
            //记录异常日志
            e.printStackTrace();
            return "执行错误"+e.getMessage();
        }
    }
}
