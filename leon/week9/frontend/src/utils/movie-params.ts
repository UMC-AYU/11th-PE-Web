export function parseMoviePage(value: string | string[] | null | undefined) {
    const page = typeof value === "string" ? Number(value) : NaN;
    return Number.isInteger(page) && page > 0 ? Math.min(page, 500) : 1;
}

export function parseMovieId(value: string) {
    const id = Number(value);
    return /^[1-9]\d*$/.test(value) && Number.isSafeInteger(id) ? id : null;
}
