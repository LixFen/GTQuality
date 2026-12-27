package com.plainston.gtquality.integration.modularui;

import com.github.bsideup.jabel.Desugar;

@Desugar
record GtToolAction(String id, String toolType, String toolName, String description, boolean requiresSide) {}
