'use client';

import React from 'react';
import { useRouter } from 'next/navigation';
import { Icon } from '@/components/ui/Icon';
import { ROUTES } from '@/constants/routes';
import { useAuth } from '@/context/AuthContext';

export interface CandidateHeaderLayoutProps {
  children: React.ReactNode;
}

/**
 * Layout mínimo exclusivo para las pantallas del CANDIDATO (CU 026).
 * No incluye DashboardLayout, Sidebar ni menú del consultor.
 */
export const CandidateHeaderLayout: React.FC<CandidateHeaderLayoutProps> = ({
  children,
}) => {
  const { logout } = useAuth();
  const router = useRouter();

  const handleLogout = () => {
    logout();
    router.replace(ROUTES.AUTH.LOGIN);
  };

  return (
    <div className="min-h-screen w-full flex flex-col bg-[#F6F6F6] text-[#000000]">
      <header className="bg-[#3B3B3B] text-white h-16 md:h-20 px-4 sm:px-8 flex items-center justify-between shadow-md select-none shrink-0">
        <div className="flex items-center gap-3">
          <div className="text-white flex items-center" aria-hidden="true">
            <Icon name="groups" size={30} />
          </div>
          <span className="font-semibold text-sm sm:text-base md:text-xl tracking-wider text-white">
            CONSULTORA CAPIT@L HUMANO
          </span>
        </div>

        <button
          type="button"
          onClick={handleLogout}
          className="flex items-center gap-2 px-3.5 py-1.5 rounded-lg bg-transparent hover:bg-white/15 active:bg-white/20 text-white/90 hover:text-white border border-transparent transition-colors cursor-pointer text-sm font-semibold"
          aria-label="Cerrar sesión"
          title="Cerrar sesión"
        >
          <Icon name="logout" size={18} />
          <span>Salir</span>
        </button>
      </header>

      <main className="flex-1 w-full max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-6 sm:py-10">
        {children}
      </main>
    </div>
  );
};

export default CandidateHeaderLayout;
