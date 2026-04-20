package com.example.rateprinter.output;

import com.example.rateprinter.dto.ExchangeRateDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Writes exchange rate information to the console (stdout).
 */
@Component
public class ConsoleRateOutputWriter implements RateOutputWriter {

    private static final Logger log = LoggerFactory.getLogger(ConsoleRateOutputWriter.class);

    @Override
    public void write(ExchangeRateDto rate) {
        log.info("RATE | {}", rate.toDisplayString());
    }
}