"use client";

import Link from "next/link";
import { usePathname, useRouter } from "next/navigation";
import { useQuery, useQueryClient } from "@tanstack/react-query";
import { getMe } from "../../api/members/me";
import { useAuthStore } from "../../stores/auth-store";
import { cn } from "../../utils/cn";
import { useAuthReady } from "./providers";

export function Header() {
    const authReady = useAuthReady();
    const accessToken = useAuthStore((state) => state.accessToken);
    const clearSession = useAuthStore((state) => state.clearSession);
    const queryClient = useQueryClient();
    const router = useRouter();
    const meQuery = useQuery({
        queryKey: ["members", "me"], queryFn: getMe,
        enabled: authReady && Boolean(accessToken), staleTime: 5 * 60 * 1000, retry: false,
    });
    const pathname = usePathname();
    const activeMenu =
        pathname === "/search"
            ? "search"
            : pathname === "/" || pathname.startsWith("/movies/")
              ? "movies"
              : pathname.startsWith("/account/")
                ? "account"
              : null;
    const focusRing =
        "focus-visible:outline-3 focus-visible:outline-offset-3 focus-visible:outline-[rgba(47,108,229,0.35)]";

    return (
        <header className="h-[90px] shrink-0 border-b border-[#e6e9ee] bg-white">
            <div className="mx-auto flex h-full w-[min(1280px,calc(100%-160px))] items-center max-lg:w-[calc(100%-48px)] max-sm:w-[calc(100%-32px)]">
                <Link
                    className={cn(
                        "inline-flex items-center gap-2.5 text-xl font-extrabold tracking-[-0.8px] text-[#17191f] no-underline",
                        focusRing,
                    )}
                    href="/?page=1"
                    aria-label="UMCine 홈"
                >
                    <span
                        className="grid size-8 place-items-center rounded-lg border-2 border-[#17191f]"
                        aria-hidden="true"
                    >
                        <img
                            className="size-[22px]"
                            src="/icons/movie.svg"
                            alt=""
                        />
                    </span>
                    <span>UMCine</span>
                </Link>

                <nav
                    className="ml-[45px] flex items-center gap-8 max-sm:hidden"
                    aria-label="주요 메뉴"
                >
                    <Link
                        className={cn(
                            "py-[30px] text-[15px] leading-[26px] font-bold text-[#616875] no-underline",
                            activeMenu === "movies" &&
                                "text-[#17191f] underline decoration-1 underline-offset-5",
                            focusRing,
                        )}
                        href="/?page=1"
                        aria-current={
                            activeMenu === "movies" ? "page" : undefined
                        }
                    >
                        영화
                    </Link>
                    <Link
                        className={cn(
                            "py-[30px] text-[15px] leading-[26px] font-bold text-[#616875] no-underline",
                            activeMenu === "search" &&
                                "text-[#17191f] underline decoration-1 underline-offset-5",
                            focusRing,
                        )}
                        href="/search?query=&page=1"
                        aria-current={
                            activeMenu === "search" ? "page" : undefined
                        }
                    >
                        검색
                    </Link>
                    <Link
                        className={cn(
                            "py-[30px] text-[15px] leading-[26px] font-bold text-[#616875] no-underline",
                            activeMenu === "account" && "text-[#17191f] underline decoration-1 underline-offset-5",
                            focusRing,
                        )}
                        href="/account/profile"
                        aria-current={activeMenu === "account" ? "page" : undefined}
                    >
                        내 정보
                    </Link>
                </nav>

                <div className="ml-auto flex items-center gap-3">
                    <Link
                        className={cn(
                            "grid size-11 place-items-center rounded-lg border border-[#dde2e9] bg-white",
                            focusRing,
                        )}
                        href="/search?query=&page=1"
                        aria-label="영화 검색"
                    >
                        <img
                            className="size-6 opacity-65"
                            src="/icons/search.svg"
                            alt=""
                        />
                    </Link>
                    {!authReady ? <span className="h-11 w-24 animate-pulse rounded-lg bg-[#e9ecf1]" aria-label="로그인 상태 확인 중" /> : !accessToken ? <Link
                        className={cn("inline-flex h-11 items-center rounded-lg bg-[#2f6ce5] px-[18px] text-sm font-bold text-white no-underline", focusRing)}
                        href="/login"
                    >로그인</Link> : <>
                        {meQuery.isPending ? <span className="h-11 w-24 animate-pulse rounded-lg bg-[#e9ecf1]" aria-label="내 정보 로딩 중" /> : <Link
                            className={cn("inline-flex h-11 items-center rounded-lg bg-[#2f6ce5] px-[18px] text-sm font-bold text-white no-underline", focusRing)}
                            href="/account/profile"
                        >{meQuery.data?.nickname ?? "마이페이지"}</Link>}
                        <button type="button" className={cn("h-11 rounded-lg border border-[#dde2e9] px-3 text-sm font-bold", focusRing)} onClick={() => {
                            clearSession();
                            queryClient.removeQueries({ queryKey: ["members"] });
                            queryClient.removeQueries({ queryKey: ["favorites"] });
                            queryClient.removeQueries({ queryKey: ["ratings"] });
                            router.replace("/login");
                        }}>로그아웃</button>
                    </>}
                </div>
            </div>
        </header>
    );
}
