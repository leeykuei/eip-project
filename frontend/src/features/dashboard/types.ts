export type DashboardModule = {
  moduleCode: string;
  order: number;
};

export type QuickLink = {
  quickLinkId: string;
  name: string;
  targetUrl: string;
  order: number;
};

export type DashboardResponse = {
  modules: DashboardModule[];
  quickLinks: QuickLink[];
};

export type DashboardConfigResponse = {
  rolePresetCode: string;
  moduleOrder: string[];
  quickLinkOrder: string[];
  updatedAt: string;
};

export type UpdateDashboardConfigRequest = {
  moduleOrder: string[];
  quickLinkOrder: string[];
};
