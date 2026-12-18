// 입력 폼에서 쓰는 고정 선택지 모음 (이력서·채용공고 공통)

// 근무 지역: 시·도 17개 + 원격
export const REGIONS: string[] = [
  '서울',
  '경기',
  '인천',
  '부산',
  '대구',
  '전남광주',
  '대전',
  '울산',
  '세종',
  '강원',
  '경남',
  '경북',
  '전북',
  '충남',
  '충북',
  '제주',
  '원격'
];

// "전국"은 여러 개 선택(이력서 희망 지역)에서만 쓰는 특별한 값
export const NATIONWIDE = '전국';

// 기술 스택 추천 목록 (자동완성용). 목록에 없는 기술도 직접 추가할 수 있다
export const SKILL_GROUPS: { label: string; skills: string[] }[] = [
  {
    label: '언어',
    skills: [
      'Java',
      'Kotlin',
      'Python',
      'JavaScript',
      'TypeScript',
      'C',
      'C++',
      'C#',
      'Go',
      'Swift',
      'SQL'
    ]
  },
  {
    label: '백엔드',
    skills: [
      'Spring Boot',
      'Spring Security',
      'Spring AI',
      'JPA',
      'MyBatis',
      'Node.js',
      'NestJS',
      'FastAPI',
      'JWT',
      'MSA',
      'Kafka',
      'gRPC'
    ]
  },
  {
    label: '프론트엔드',
    skills: ['React', 'Next.js', 'Vue.js', 'Redux', 'HTML', 'CSS', 'Tailwind CSS', 'Jest']
  },
  {
    label: '모바일',
    skills: ['Android', 'Jetpack Compose', 'SwiftUI', 'UIKit', 'Firebase']
  },
  {
    label: '데이터베이스',
    skills: ['MySQL', 'MariaDB', 'PostgreSQL', 'Oracle', 'MongoDB', 'Redis']
  },
  {
    label: '클라우드·DevOps',
    skills: ['AWS', 'GCP', 'Docker', 'Kubernetes', 'Terraform', 'GitHub Actions', 'Linux', 'Git']
  },
  {
    label: 'AI·데이터',
    skills: [
      'PyTorch',
      'TensorFlow',
      'LangChain',
      'RAG',
      'MLflow',
      'Pandas',
      'Spark',
      'Airflow',
      'BigQuery',
      'Tableau'
    ]
  },
  {
    label: '협업·기획·디자인',
    skills: [
      'Figma',
      'JIRA',
      'Notion',
      'Postman',
      'Selenium',
      '서비스 기획',
      '요구사항 정의',
      '애자일'
    ]
  }
];

// 자동완성에서 쓰기 쉽게 한 줄로 펼친 목록
export const SKILLS = SKILL_GROUPS.flatMap((g) => g.skills);

// 쉼표로 이어진 문자열 → 배열 ("Java, Spring Boot" → ['Java', 'Spring Boot'])
export function splitList(value: string | null | undefined) {
  return (value ?? '')
    .split(',')
    .map((s) => s.trim())
    .filter(Boolean);
}

// 배열 → 쉼표로 이은 문자열 (서버에는 지금처럼 문자열 한 칸으로 저장)
export function joinList(values: string[]) {
  return values.join(', ');
}
