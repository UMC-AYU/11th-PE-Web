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
import org.umc.umc11thspring5week.dto.CreateFavoriteRequest;
import org.umc.umc11thspring5week.entity.Favorite;
import org.umc.umc11thspring5week.entity.Member;
import org.umc.umc11thspring5week.repository.FavoriteRepository;
import org.umc.umc11thspring5week.repository.MemberRepository;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class FavoriteApiTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private MemberRepository memberRepository;
    @Autowired
    private FavoriteRepository favoriteRepository;
    @Autowired
    private JwtProvider jwtProvider;

    private Member member;
    private String authorization;

    @BeforeEach
    void setUp() {
        member = memberRepository.saveAndFlush(new Member("favorite-api@example.test", "test-hash", "즐겨찾기테스트"));
        authorization = "Bearer " + jwtProvider.issue(member.getMemberId());
    }

    @Test
    @DisplayName("토큰 없이 POST /favorites를 호출하면 401 AUTH401_2를 반환한다")
    void missingTokenReturns401Auth4012() throws Exception {
        mockMvc.perform(post("/favorites")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateFavoriteRequest(550L))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.isSuccess").value(false))
                .andExpect(jsonPath("$.code").value("AUTH401_2"));
    }

    @Test
    @DisplayName("유효한 토큰으로 POST /favorites를 호출하면 201과 영화 ID를 반환한다")
    void validTokenCreatesFavoriteAndReturns201() throws Exception {
        mockMvc.perform(post("/favorites")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateFavoriteRequest(550L))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("COMMON201"))
                .andExpect(jsonPath("$.result.movieId").value(550));
    }

    @Test
    @DisplayName("중복 즐겨찾기 요청은 409 FAVORITE409_1을 반환한다")
    void duplicateFavoriteReturns409Favorite4091() throws Exception {
        favoriteRepository.saveAndFlush(new Favorite(member, 550L));

        mockMvc.perform(post("/favorites")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateFavoriteRequest(550L))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("FAVORITE409_1"));
    }

    @Test
    @DisplayName("즐겨찾기하지 않은 영화는 200과 isFavorite false를 반환한다")
    void movieNotFavoritedReturns200AndFalse() throws Exception {
        mockMvc.perform(get("/favorites/550").header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.isFavorite").value(false));
    }

    @Test
    @DisplayName("Swagger 문서 JSON은 토큰 없이 200으로 열린다")
    void openApiDocumentIsPublic() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/favorites'].post.security[0].bearerAuth").isArray());
    }
}
