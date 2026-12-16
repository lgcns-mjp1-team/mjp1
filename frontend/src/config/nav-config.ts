import { NavGroup } from '@/types';

/**
 * Navigation configuration with RBAC support
 *
 * This configuration is used for both the sidebar navigation and Cmd+K bar.
 * Items are organized into groups, each rendered with a SidebarGroupLabel.
 *
 * RBAC Access Control:
 * Each navigation item can have an `access` property that controls visibility
 * based on permissions, plans, features, roles, and organization context.
 *
 * Examples:
 *
 * 1. Require organization:
 *    access: { requireOrg: true }
 *
 * 2. Require specific permission:
 *    access: { requireOrg: true, permission: 'org:teams:manage' }
 *
 * 3. Require specific plan:
 *    access: { plan: 'pro' }
 *
 * 4. Require specific feature:
 *    access: { feature: 'premium_access' }
 *
 * 5. Require specific role:
 *    access: { role: 'admin' }
 *
 * 6. Multiple conditions (all must be true):
 *    access: { requireOrg: true, permission: 'org:teams:manage', plan: 'pro' }
 *
 * Note: The `visible` function is deprecated but still supported for backward compatibility.
 * Use the `access` property for new items.
 */
export const seekerNavGroups: NavGroup[] = [
  {
    label: '메뉴',
    items: [
      {
        title: '대시보드',
        url: '/dashboard/overview',
        icon: 'dashboard',
        isActive: false,
        items: []
      },
      {
        title: '내 이력서',
        url: '/dashboard/resume',
        icon: 'forms',
        isActive: false,
        items: []
      },
      {
        title: '공고 목록',
        url: '/dashboard/jobs',
        icon: 'product',
        isActive: false,
        items: []
      },
      {
        title: '내 지원 내역',
        url: '/dashboard/applications',
        icon: 'teams',
        isActive: false,
        items: []
      },
      {
        title: '챗봇',
        url: '/dashboard/chat',
        icon: 'chat',
        isActive: false,
        items: []
      }
    ]
  }
];

export const recruiterNavGroups: NavGroup[] = [
  {
    label: '메뉴',
    items: [
      {
        title: '대시보드',
        url: '/dashboard/overview',
        icon: 'dashboard',
        isActive: false,
        items: []
      },
      {
        title: '내 공고',
        url: '/dashboard/recruiter/jobs',
        icon: 'product',
        isActive: false,
        items: []
      },
      {
        title: '지원자 관리',
        url: '/dashboard/recruiter/applicants',
        icon: 'teams',
        isActive: false,
        items: []
      },
      {
        title: '이력서 검색',
        url: '/dashboard/recruiter/resumes',
        icon: 'forms',
        isActive: false,
        items: []
      }
    ]
  }
];
