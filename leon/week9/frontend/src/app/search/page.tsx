import { parseMoviePage } from "../../utils/movie-params";
import { SearchPage } from "../../views/movies/search-page";

export default async function Page({ searchParams }: PageProps<"/search">) {
    const { query, page } = await searchParams;
    return <SearchPage query={typeof query === "string" ? query : ""} page={parseMoviePage(page)} />;
}
