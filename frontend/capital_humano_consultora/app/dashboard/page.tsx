'use client';

import React from 'react';
import { DashboardLayout } from '@/components/layouts/DashboardLayout';
import { ConsultorDashboardScreen } from '@/features/dashboard';

export default function DashboardPage() {
  return (
    <DashboardLayout>
      <ConsultorDashboardScreen />
    </DashboardLayout>
  );
}
