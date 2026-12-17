import PageContainer from '@/components/layout/page-container';
import { SearchExplorer } from '@/components/search/search-explorer';

export default async function OverViewLayout() {
  return (
    <PageContainer>
      <div className='flex flex-1 flex-col gap-4'>
        <SearchExplorer />
      </div>
    </PageContainer>
  );
}
