'use client';

import React from 'react';
import Link from 'next/link';
import { useAuth } from '@/context/AuthContext';
import { Icon, IconName } from '@/components/ui/Icon';
import { ROUTES } from '@/constants/routes';

interface DashboardModuleCard {
  title: string;
  description: string;
  href: string;
  icon: IconName;
}

const OPERACION_PRINCIPAL: DashboardModuleCard[] = [
  {
    title: 'Puestos',
    description: 'Administración de perfiles y puestos laborales disponibles.',
    href: ROUTES.CONSULTOR.PUESTOS_NUEVO,
    icon: 'work',
  },
  {
    title: 'Evaluaciones',
    description: 'Gestión y seguimiento de procesos de evaluación activos.',
    href: ROUTES.CONSULTOR.EVALUACIONES_NUEVA,
    icon: 'groups',
  },
  {
    title: 'Orden de Méritos',
    description: 'Consulta de rankings y resultados finales de candidatos.',
    href: ROUTES.CONSULTOR.ORDEN_MERITOS,
    icon: 'format_list_numbered',
  },
];

const CONFIGURACION_EVALUACION: DashboardModuleCard[] = [
  {
    title: 'Competencias',
    description: 'Definición de competencias evaluables del sistema.',
    href: ROUTES.CONSULTOR.COMPETENCIAS,
    icon: 'check_square',
  },
  {
    title: 'Factores',
    description: 'Configuración de factores asociados a cada competencia.',
    href: ROUTES.CONSULTOR.FACTORES_NUEVO,
    icon: 'puzzle',
  },
  {
    title: 'Preguntas',
    description: 'Banco de preguntas para los cuestionarios.',
    href: ROUTES.CONSULTOR.PREGUNTAS,
    icon: 'file_question',
  },
  {
    title: 'Opciones de respuesta',
    description: 'Escalas y alternativas de respuesta disponibles.',
    href: ROUTES.CONSULTOR.OPCIONES_RESPUESTA,
    icon: 'assignment',
  },
];

function ModuleCard({ item }: { item: DashboardModuleCard }) {
  return (
    <Link
      href={item.href}
      className="group flex flex-col justify-between bg-white rounded-2xl border border-[#E2DCF0] p-6 shadow-[0_1px_3px_rgba(31,21,58,0.04)] hover:border-[#896ECB] hover:shadow-md transition-all duration-200 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#684FA8] focus-visible:ring-offset-2"
    >
      <div className="flex items-start justify-between mb-6">
        <div className="w-11 h-11 rounded-xl bg-[#F3EFFC] text-[#3F2581] flex items-center justify-center group-hover:bg-[#EADDFF] transition-colors shrink-0">
          <Icon name={item.icon} size={22} />
        </div>
        <Icon
          name="arrow_forward"
          size={18}
          className="text-[#A59EB8] group-hover:text-[#3F2581] group-hover:translate-x-0.5 transition-all mt-1 shrink-0"
        />
      </div>

      <div>
        <h3 className="text-base sm:text-[17px] font-bold text-[#1F153A] group-hover:text-[#3F2581] transition-colors">
          {item.title}
        </h3>
        <p className="text-xs sm:text-[13px] text-[#6E687E] mt-1.5 leading-relaxed">
          {item.description}
        </p>
      </div>
    </Link>
  );
}

export const ConsultorDashboardScreen: React.FC = () => {
  const { user } = useAuth();

  const saludo = user?.genero === 'M' ? 'Bienvenido' : 'Bienvenida';
  const primerNombre =
    user?.firstName?.trim() ||
    user?.name?.trim().split(/\s+/)[0] ||
    'Consultor';

  return (
    <div className="w-full max-w-6xl mx-auto pb-12 flex flex-col gap-7">
      {/* Encabezado de contexto */}
      <p className="text-sm font-bold text-[#3F2581]">
        Panel de Gestión Consultor
      </p>

      {/* Tarjeta de Bienvenida */}
      <section className="bg-white rounded-2xl border border-[#E2DCF0] px-7 sm:px-9 py-7 sm:py-8 shadow-[0_1px_3px_rgba(31,21,58,0.04)]">
        <h1 className="text-2xl sm:text-[28px] font-bold text-[#1F153A] tracking-tight">
          ¡{saludo}, {primerNombre}!
        </h1>
        <p className="text-sm sm:text-base text-[#666076] mt-2">
          Seleccioná un módulo para comenzar a operar o configurar las evaluaciones.
        </p>
      </section>

      {/* Sección: Operación Principal */}
      <section className="flex flex-col gap-4">
        <div className="flex items-center gap-4">
          <h2 className="text-base font-bold text-[#221644] whitespace-nowrap">
            Operación Principal
          </h2>
          <div className="h-px flex-1 bg-[#E5E2EE]" aria-hidden="true" />
        </div>

        <div className="grid grid-cols-1 md:grid-cols-3 gap-5">
          {OPERACION_PRINCIPAL.map((item) => (
            <ModuleCard key={item.title} item={item} />
          ))}
        </div>
      </section>

      {/* Sección: Configuración de Evaluación */}
      <section className="flex flex-col gap-4">
        <div className="flex items-center gap-4">
          <h2 className="text-base font-bold text-[#221644] whitespace-nowrap">
            Configuración de Evaluación
          </h2>
          <div className="h-px flex-1 bg-[#E5E2EE]" aria-hidden="true" />
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-5">
          {CONFIGURACION_EVALUACION.map((item) => (
            <ModuleCard key={item.title} item={item} />
          ))}
        </div>
      </section>
    </div>
  );
};

export default ConsultorDashboardScreen;
