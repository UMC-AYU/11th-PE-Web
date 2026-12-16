package org.umc.umc11thspring5week.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.umc.umc11thspring5week.auth.JwtProvider;
import org.umc.umc11thspring5week.dto.CreateMovieRecordRequest;
import org.umc.umc11thspring5week.entity.Favorite;
import org.umc.umc11thspring5week.entity.Member;
import org.umc.umc11thspring5week.entity.Rating;
import org.umc.umc11thspring5week.repository.FavoriteRepository;
import org.umc.umc11thspring5week.repository.MemberRepository;
import org.umc.umc11thspring5week.repository.RatingRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doReturn;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:movie-record-api;MODE=MySQL;DB_CLOSE_DELAY=-1"
})
@AutoConfigureMockMvc
class MovieRecordApiTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private MemberRepository memberRepository;
    @Autowired
    private RatingRepository ratingRepository;
    @Autowired
    private JwtProvider jwtProvider;

    @MockitoSpyBean
    private FavoriteRepository favoriteRepository;

    private Member member;
    private String authorization;

    @BeforeEach
    void setUp() {
        favoriteRepository.deleteAllInBatch();
        ratingRepository.deleteAllInBatch();
        memberRepository.deleteAllInBatch();
        member = memberRepository.saveAndFlush(new Member("movie-record-api@example.test", "test-hash", "롤백테스트"));
        favoriteRepository.saveAndFlush(new Favorite(member, 238L));
        ratingRepository.saveAndFlush(new Rating(member, 680L, 4, "기존 평점"));
        authorization = "Bearer " + jwtProvider.issue(member.getMemberId());
    }

    @Test
    @DisplayName("이미 즐겨찾기한 영화의 기록은 409 FAVORITE409_1이고 평점 개수가 유지된다")
    void existingFavoriteReturns409WithoutPersistingRating() throws Exception {
        long beforeCount = ratingRepository.count();

        mockMvc.perform(post("/movie-records")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CreateMovieRecordRequest(238L, 5, "중복 즐겨찾기", true))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("FAVORITE409_1"));

        assertThat(ratingRepository.count()).isEqualTo(beforeCount);
        assertThat(ratingRepository.existsByMember_MemberIdAndMovieId(member.getMemberId(), 238L)).isFalse();
    }

    @Test
    @DisplayName("평점 INSERT 후 즐겨찾기 UNIQUE 위반은 409이며 평점 개수를 롤백한다")
    void failedFavoriteInsertReturns409AndRollsBackRating() throws Exception {
        long beforeCount = ratingRepository.count();
        // Reproduce a favorite committed concurrently after the precheck.
        // The INSERT and the database UNIQUE constraint still execute for real.
        doReturn(false).when(favoriteRepository)
                .existsByMember_MemberIdAndMovieId(member.getMemberId(), 238L);

        mockMvc.perform(post("/movie-records")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CreateMovieRecordRequest(238L, 5, "두 번째 INSERT 실패", true))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("FAVORITE409_1"));

        assertThat(ratingRepository.count()).as("즐겨찾기 저장 실패 후 평점 행 수").isEqualTo(beforeCount);
        assertThat(ratingRepository.existsByMember_MemberIdAndMovieId(member.getMemberId(), 238L)).isFalse();
        assertThat(favoriteRepository.count()).isEqualTo(1);
    }
}
