import { notFound } from "next/navigation";
import { parseMovieId } from "../../../utils/movie-params";
import { MovieDetailPage } from "../../../views/movies/movie-detail-page";

export default async function Page({ params }: PageProps<"/movies/[movieId]">) {
    const id = parseMovieId((await params).movieId);
    if (id === null) notFound();
    return <MovieDetailPage id={id} />;
}
