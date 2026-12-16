'use client';

import { api } from '@/lib/api';
import { useMeStore } from '@/stores/me';
import { useRouter } from 'next/navigation';
import { useEffect, useState } from 'react';

export default function AuthGuard({ children }: { children: React.ReactNode }) {
  const router = useRouter();
  const [ready, setReady] = useState(false);

  useEffect(() => {
    async function load() {
      if (!localStorage.getItem('accessToken')) {
        router.push('/login');
        return;
      }
      try {
        const me = await api('/api/members/me');
        useMeStore.getState().setMe(me);
        setReady(true);
      } catch {
        localStorage.removeItem('accessToken');
        router.push('/login');
      }
    }
    load();
  }, [router]);

  return ready ? <>{children}</> : null;
}
