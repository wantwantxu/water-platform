package com.bixww.xcommon.constants;

import com.bixww.common.constants.Constants;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class Configuration {

    @Value("${platform.split.char:;}")
    public String splitChar = Constants.SEMICOLON;

}
