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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.umc.umc11thspring5week.auth.JwtProvider;
import org.umc.umc11thspring5week.dto.CreateRatingRequest;
import org.umc.umc11thspring5week.entity.Member;
import org.umc.umc11thspring5week.repository.MemberRepository;
import org.umc.umc11thspring5week.repository.RatingRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class RatingApiTest {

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

    private Member member;

    @BeforeEach
    void setUp() {
        member = memberRepository.saveAndFlush(new Member("rating-api@example.test", "test-hash", "평점테스트"));
    }

    @Test
    @DisplayName("토큰 없이 POST /ratings를 호출하면 401 AUTH401_2와 저장되지 않은 평점을 확인한다")
    void missingTokenReturns401Auth4012WithoutSavingRating() throws Exception {
        long beforeCount = ratingRepository.count();

        mockMvc.perform(post("/ratings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateRatingRequest(550L, 5, "인증 필요"))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.isSuccess").value(false))
                .andExpect(jsonPath("$.code").value("AUTH401_2"));

        assertThat(ratingRepository.count()).isEqualTo(beforeCount);
    }

    @Test
    @DisplayName("유효한 JWT로 POST /ratings를 호출하면 201 COMMON201과 토큰 회원의 평점을 저장한다")
    void validTokenReturns201AndPersistsRatingForTokenOwner() throws Exception {
        String authorization = "Bearer " + jwtProvider.issue(member.getMemberId());

        mockMvc.perform(post("/ratings")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateRatingRequest(550L, 5, "인생 영화"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.isSuccess").value(true))
                .andExpect(jsonPath("$.code").value("COMMON201"))
                .andExpect(jsonPath("$.result.movieId").value(550))
                .andExpect(jsonPath("$.result.score").value(5));

        assertThat(ratingRepository.existsByMember_MemberIdAndMovieId(member.getMemberId(), 550L)).isTrue();
    }
}
