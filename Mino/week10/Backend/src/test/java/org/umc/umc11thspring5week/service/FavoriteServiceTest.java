package org.umc.umc11thspring5week.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.umc.umc11thspring5week.dto.CreateFavoriteRequest;
import org.umc.umc11thspring5week.dto.FavoriteResponse;
import org.umc.umc11thspring5week.entity.Favorite;
import org.umc.umc11thspring5week.entity.Member;
import org.umc.umc11thspring5week.exception.BusinessException;
import org.umc.umc11thspring5week.repository.FavoriteRepository;
import org.umc.umc11thspring5week.repository.MemberRepository;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FavoriteServiceTest {

    @Mock
    private FavoriteRepository favoriteRepository;

    @Mock
    private MemberRepository memberRepository;

    @InjectMocks
    private FavoriteService favoriteService;

    private final Member member = new Member("challenger@example.test", "test-hash", "영화조아");

    @Test
    @DisplayName("아직 즐겨찾기하지 않은 영화면 저장하고 영화 ID를 반환한다")
    void savesFavoriteForMovieNotPreviouslyFavorited() {
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        when(favoriteRepository.saveAndFlush(any(Favorite.class)))
                .thenReturn(new Favorite(member, 550L));

        FavoriteResponse response = favoriteService.create(1L, new CreateFavoriteRequest(550L));

        assertThat(response.movieId()).isEqualTo(550L);
        verify(favoriteRepository).saveAndFlush(any(Favorite.class));
    }

    @Test
    @DisplayName("중복 즐겨찾기는 FAVORITE409_1 예외를 던지고 저장하지 않는다")
    void duplicateFavoriteThrowsFavorite409WithoutSaving() {
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        when(favoriteRepository.existsByMember_MemberIdAndMovieId(1L, 550L)).thenReturn(true);

        assertThatThrownBy(() -> favoriteService.create(1L, new CreateFavoriteRequest(550L)))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode.code")
                .isEqualTo("FAVORITE409_1");

        verify(favoriteRepository, never()).saveAndFlush(any());
    }
}
