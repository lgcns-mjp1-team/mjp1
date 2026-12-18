import { create } from 'zustand';

// 상세 화면이 불러온 제목(공고 제목 등)을 브레드크럼에 전달하는 저장소
type BreadcrumbState = {
  title: string | null;
  setTitle: (title: string | null) => void;
};

export const useBreadcrumbStore = create<BreadcrumbState>((set) => ({
  title: null,
  setTitle: (title) => set({ title })
}));
