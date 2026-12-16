const MOVIE_ENDPOINT = /^(movie\/(popular|[1-9]\d*)|search\/movie)$/;

export async function GET(
  request: Request,
  { params }: { params: Promise<{ path: string[] }> },
) {
  const { path } = await params;
  const endpoint = path.join("/");
  if (!MOVIE_ENDPOINT.test(endpoint)) {
    return Response.json({ message: "지원하지 않는 영화 요청이에요." }, { status: 404 });
  }

  const search = new URL(request.url).searchParams;
  const page = Number(search.get("page") || 1);
  if (!Number.isInteger(page) || page < 1 || page > 500) {
    return Response.json({ message: "페이지는 1~500 사이여야 해요." }, { status: 400 });
  }
  const query = search.get("query")?.trim() || "";
  if (endpoint === "search/movie" && (!query || query.length > 200)) {
    return Response.json({ message: "검색어를 1~200자로 입력해 주세요." }, { status: 400 });
  }

  const token = process.env.TMDB_ACCESS_TOKEN?.trim() || "";
  if (!/^[\x21-\x7E]+$/.test(token) || /^(YOUR_|REPLACE_|<)/i.test(token)) {
    return Response.json({ message: "영화 서비스 연결 설정을 확인해 주세요." }, { status: 503 });
  }

  try {
    const baseUrl = process.env.NEXT_PUBLIC_TMDB_API_BASE_URL || "https://api.themoviedb.org/3";
    const url = new URL(`${baseUrl.replace(/\/+$/, "")}/${endpoint}`);
    url.searchParams.set("language", "ko-KR");
    if (endpoint === "movie/popular" || endpoint === "search/movie") {
      url.searchParams.set("page", String(page));
    }
    if (endpoint === "search/movie") {
      url.searchParams.set("query", query);
      url.searchParams.set("include_adult", "false");
    }

    const response = await fetch(url, {
      headers: { accept: "application/json", Authorization: `Bearer ${token}` },
      signal: AbortSignal.any([request.signal, AbortSignal.timeout(10_000)]),
      cache: "no-store",
    });
    if (!response.ok) {
      return Response.json(
        { message: "영화 정보를 불러오지 못했어요." },
        { status: response.status === 404 ? 404 : 502 },
      );
    }
    return Response.json(await response.json(), { headers: { "Cache-Control": "no-store" } });
  } catch {
    return Response.json({ message: "영화 서비스에 연결하지 못했어요." }, { status: 502 });
  }
}
