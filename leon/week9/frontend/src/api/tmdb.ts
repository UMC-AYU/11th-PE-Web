import ky, { HTTPError } from "ky";
import type { Movie, MoviePage } from "../types/movie";

const tmdb = ky.create({
    prefix: "/api/tmdb",
    timeout: 35_000,
    retry: { limit: 0 },
});

export function getPopularMovies(page: number, signal?: AbortSignal) {
    return tmdb.get("popular", { searchParams: { page }, signal }).json<MoviePage>();
}

export function searchMovies(query: string, page: number, signal?: AbortSignal) {
    return tmdb.get("search", { searchParams: { query, page }, signal }).json<MoviePage>();
}

export function getMovieDetail(id: number, signal?: AbortSignal) {
    return tmdb.get(String(id), { signal }).json<Movie>();
}

export function getMovieError(error: unknown) {
    if (error instanceof HTTPError) {
        const data = error.data;
        if (data && typeof data === "object" && "message" in data && typeof data.message === "string") {
            return data.message;
        }
    }
    return "영화 정보를 불러오지 못했어요. 잠시 후 다시 시도해 주세요.";
}

export function isNotFound(error: unknown) {
    return error instanceof HTTPError && error.response.status === 404;
}
