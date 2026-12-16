import { create } from 'zustand';

export type Me = {
  id: number;
  email: string;
  name: string;
  role: 'SEEKER' | 'RECRUITER';
};

type MeState = { me: Me | null; setMe: (me: Me | null) => void };

export const useMeStore = create<MeState>((set) => ({
  me: null,
  setMe: (me) => set({ me })
}));
