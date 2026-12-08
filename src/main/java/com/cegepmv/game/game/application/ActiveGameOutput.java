package com.cegepmv.game.game.application;

import java.util.List;

public record ActiveGameOutput(String gameId, List<String> heroIds) {}
