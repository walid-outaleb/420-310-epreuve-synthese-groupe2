package com.cegepmv.game.lobby.application;

import com.cegepmv.game.lobby.domain.HeroGateway;
import com.cegepmv.game.lobby.domain.HeroId;
import com.cegepmv.game.lobby.domain.HeroReference;
import com.cegepmv.game.lobby.domain.Lobby;
import com.cegepmv.game.lobby.domain.LobbyId;
import com.cegepmv.game.lobby.domain.LobbyRepository;
import com.cegepmv.game.lobby.domain.PlayerId;
import com.cegepmv.game.lobby.domain.exception.ForbiddenSelectionException;
import com.cegepmv.game.lobby.domain.exception.HeroInGameException;
import com.cegepmv.game.lobby.domain.exception.InvalidHeroSelectionException;

public class SelectHeroUseCase {

    private final LobbyRepository lobbyRepository;
    private final HeroGateway heroGateway;
    private final LobbyOutputMapper outputMapper;

    public SelectHeroUseCase(
            LobbyRepository lobbyRepository, HeroGateway heroGateway, LobbyOutputMapper outputMapper) {
        this.lobbyRepository = lobbyRepository;
        this.heroGateway = heroGateway;
        this.outputMapper = outputMapper;
    }

    public LobbyOutput execute(SelectHeroCommand command) {
        if (command.heroId() == null || command.heroId().isBlank()) {
            throw new InvalidHeroSelectionException();
        }
        PlayerId playerId = new PlayerId(command.playerId());
        if (!playerId.equals(new PlayerId(command.requesterId()))) {
            throw new ForbiddenSelectionException("Un joueur ne peut choisir un héros que pour lui-même.");
        }
        Lobby lobby = lobbyRepository.fetchById(new LobbyId(command.lobbyId()));
        HeroReference hero = heroGateway.fetchHero(new HeroId(command.heroId()));
        if (!hero.isOwnedBy(playerId)) {
            throw new ForbiddenSelectionException("Un joueur ne peut choisir que ses propres héros.");
        }
        lobby.selectHero(playerId, hero.asSelection());
        if (lobbyRepository.isHeroInGame(hero.id())) {
            throw new HeroInGameException();
        }
        lobbyRepository.save(lobby);
        return outputMapper.toOutput(lobby);
    }
}
