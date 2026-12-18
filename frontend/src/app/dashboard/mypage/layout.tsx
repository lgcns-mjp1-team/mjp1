import { SeekerOnly } from '@/components/seeker/SeekerOnly';

// 이 폴더 아래 화면은 구직자 전용
export default function Layout({ children }: { children: React.ReactNode }) {
  return <SeekerOnly>{children}</SeekerOnly>;
}
