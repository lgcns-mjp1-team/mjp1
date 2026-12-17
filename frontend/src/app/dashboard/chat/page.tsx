import { AiChat } from '@/features/ai-chat/components/ai-chat';

export const metadata = {
  title: 'Dashboard: AI Chat'
};

export default function Page() {
  return (
    <div className='flex min-h-0 flex-1 p-4 md:p-6'>
      <AiChat />
    </div>
  );
}
