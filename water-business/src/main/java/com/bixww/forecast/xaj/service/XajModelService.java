package com.bixww.forecast.xaj.service;

import com.bixww.forecast.xaj.hydrologicalModel.RunoffConcentrationResult;

import java.util.List;

public interface XajModelService {

    RunoffConcentrationResult runXajForecast(Integer planId, List<Double> list);

    RunoffConcentrationResult runXajForecast(Integer planId);

    RunoffConcentrationResult enhanceWithRealisticBaseflow(String stcd, RunoffConcentrationResult raw);

    void printResultDebug(RunoffConcentrationResult r, String stcd);
}
