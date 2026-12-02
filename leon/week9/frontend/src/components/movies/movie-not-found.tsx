import Link from "next/link";

export function MovieNotFound() {
    return (
        <main className="grid min-h-[calc(100vh-150px)] flex-1 place-items-center bg-[#f7f8fa] px-6 text-center">
            <div>
                <p className="mb-6 text-xl font-bold text-[#596170]">영화를 찾을 수 없어요.</p>
                <Link
                    className="inline-flex h-11 items-center rounded-lg bg-[#2f6ce5] px-5 text-sm font-bold text-white focus-visible:outline-3 focus-visible:outline-offset-3 focus-visible:outline-[#2f6ce5]/35"
                    href="/?page=1"
                >
                    영화 목록으로
                </Link>
            </div>
        </main>
    );
}
