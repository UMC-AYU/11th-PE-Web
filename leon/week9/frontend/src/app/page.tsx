import { parseMoviePage } from "../utils/movie-params";
import { MovieListPage } from "../views/movies/movie-list-page";

export default async function Page({ searchParams }: PageProps<"/">) {
    const { page } = await searchParams;
    return <MovieListPage page={parseMoviePage(page)} />;
}
