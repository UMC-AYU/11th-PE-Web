"use client";

import { useRouter } from "next/navigation";
import { useEffect, type ReactNode } from "react";
import { useQuery } from "@tanstack/react-query";
import { getMe } from "../../api/members/me";
import { LoadState } from "../movies/load-state";
import { useAuthStore } from "../../stores/auth-store";
import { useAuthReady } from "./providers";

export function AuthLayout({ children }: { children: ReactNode }) {
    const authReady = useAuthReady();
    const accessToken = useAuthStore((state) => state.accessToken);
    const router = useRouter();
    const meQuery = useQuery({
        queryKey: ["members", "me"], queryFn: getMe,
        enabled: authReady && Boolean(accessToken), staleTime: 5 * 60 * 1000, retry: false,
    });

    useEffect(() => {
        if (authReady && !accessToken) router.replace("/login");
    }, [authReady, accessToken, router]);

    if (!authReady || !accessToken || meQuery.isPending) return <main className="flex-1"><LoadState message="내 정보를 확인하는 중이에요." loading /></main>;
    if (meQuery.isError) return <main className="flex-1"><LoadState message="내 정보를 불러오지 못했어요." onRetry={() => void meQuery.refetch()} /></main>;
    return children;
}
