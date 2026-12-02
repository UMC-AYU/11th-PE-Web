"use client";

import { useRouter } from "next/navigation";
import { useEffect, type ReactNode } from "react";
import { useAuthStore } from "../../stores/auth-store";
import { LoadState } from "../movies/load-state";
import { useAuthReady } from "./providers";

export function GuestLayout({ children }: { children: ReactNode }) {
    const authReady = useAuthReady();
    const accessToken = useAuthStore((state) => state.accessToken);
    const router = useRouter();

    useEffect(() => {
        if (authReady && accessToken) router.replace("/?page=1");
    }, [authReady, accessToken, router]);

    if (!authReady || accessToken) {
        return <main className="flex-1"><LoadState message="로그인 상태를 확인하는 중이에요." loading /></main>;
    }

    return children;
}
