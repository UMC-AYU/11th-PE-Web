import { HTTPError } from "ky";
import type { NextRequest } from "next/server";
import { getMovieDetail, getMovieError, getPopularMovies, searchMovies } from "../../../../server/tmdb";
import { parseMovieId, parseMoviePage } from "../../../../utils/movie-params";

export async function GET(request: NextRequest, { params }: RouteContext<"/api/tmdb/[operation]">) {
    const { operation } = await params;
    const { searchParams } = request.nextUrl;
    const page = parseMoviePage(searchParams.get("page"));
    const id = parseMovieId(operation);
    const { signal } = request;

    try {
        if (operation === "popular") {
            return Response.json(await getPopularMovies(page, signal));
        }

        if (operation === "search") {
            const query = searchParams.get("query")?.trim();
            if (!query) return Response.json({ message: "검색어를 입력해 주세요." }, { status: 400 });
            return Response.json(await searchMovies(query, page, signal));
        }

        if (id === null) return Response.json({ message: "영화를 찾을 수 없어요." }, { status: 404 });
        return Response.json(await getMovieDetail(id, signal));
    } catch (error) {
        if (id !== null && error instanceof HTTPError && error.response.status === 404) {
            return Response.json({ message: "영화를 찾을 수 없어요." }, { status: 404 });
        }

        return Response.json({ message: getMovieError(error) }, { status: 502 });
    }
}
