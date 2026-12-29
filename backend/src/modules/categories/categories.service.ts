import { Injectable, OnModuleInit, Logger } from '@nestjs/common';
import { PrismaService } from '../../prisma/prisma.service';

@Injectable()
export class CategoriesService implements OnModuleInit {
  private readonly logger = new Logger(CategoriesService.name);

  constructor(private readonly prisma: PrismaService) {}

  async onModuleInit() {
    await this.seedInitialCategoriesIfEmpty();
  }

  async getAllCategories() {
    return this.prisma.category.findMany({
      orderBy: { displayOrder: 'asc' },
      include: {
        subcategories: true,
        _count: {
          select: { products: true },
        },
      },
    });
  }

  private async seedInitialCategoriesIfEmpty() {
    try {
      const count = await this.prisma.category.count();
      if (count > 0) return;

      const initialData = [
        {
          name: 'Software & Applications',
          slug: 'software-and-applications',
          description: 'Desktop software, Mobile applications, SaaS tools, Plugins and Extensions',
          iconName: 'Terminal',
          displayOrder: 1,
          subcategories: [
            { name: 'Desktop Software', slug: 'desktop-software' },
            { name: 'Mobile Applications', slug: 'mobile-applications' },
            { name: 'SaaS Tools', slug: 'saas-tools' },
            { name: 'Plugins & Addons', slug: 'plugins-addons' },
            { name: 'Browser Extensions', slug: 'browser-extensions' },
          ],
        },
        {
          name: 'AI & Artificial Intelligence',
          slug: 'ai-and-artificial-intelligence',
          description: 'AI agents, AI prompts, Automation tools, Fine-tuned models and Workflow templates',
          iconName: 'Psychology',
          displayOrder: 2,
          subcategories: [
            { name: 'Autonomous AI Agents', slug: 'autonomous-ai-agents' },
            { name: 'System Prompts & Packs', slug: 'system-prompts-packs' },
            { name: 'AI Automation Workflows', slug: 'ai-automation-workflows' },
            { name: 'Distributable Models', slug: 'distributable-models' },
          ],
        },
        {
          name: 'Graphic Design',
          slug: 'graphic-design',
          description: 'Logos, Brand identity kits, Flyers, Vector illustrations, Social media bundles',
          iconName: 'Palette',
          displayOrder: 3,
          subcategories: [
            { name: 'Brand Identity Kits', slug: 'brand-identity-kits' },
            { name: 'Logo Templates', slug: 'logo-templates' },
            { name: 'Vector Illustrations', slug: 'vector-illustrations' },
            { name: 'Social Media Packs', slug: 'social-media-packs' },
          ],
        },
        {
          name: 'Architecture & 3D',
          slug: 'architecture-and-3d',
          description: 'BIM architectural plans, CAD drawings, Blender scenes, 3D models and Textures',
          iconName: 'ViewInAr',
          displayOrder: 4,
          subcategories: [
            { name: 'Architectural Plans', slug: 'architectural-plans' },
            { name: 'BIM & IFC Projects', slug: 'bim-ifc-projects' },
            { name: '3D Models (FBX, OBJ)', slug: '3d-models-fbx-obj' },
            { name: 'Blender Environments', slug: 'blender-environments' },
            { name: 'PBR Textures & Materials', slug: 'pbr-textures-materials' },
          ],
        },
        {
          name: 'Development',
          slug: 'development',
          description: 'Full-stack source code, Mobile app templates, API components, UI kits',
          iconName: 'Code',
          displayOrder: 5,
          subcategories: [
            { name: 'Full-Stack Templates', slug: 'full-stack-templates' },
            { name: 'Mobile Apps (Android/iOS)', slug: 'mobile-apps-android-ios' },
            { name: 'UI Kits', slug: 'ui-kits' },
            { name: 'Automation Scripts', slug: 'automation-scripts' },
          ],
        },
        {
          name: 'Education',
          slug: 'education',
          description: 'Technical e-books, Masterclasses, Cheat sheets, Academic curricula',
          iconName: 'School',
          displayOrder: 6,
          subcategories: [
            { name: 'Technical E-Books', slug: 'technical-ebooks' },
            { name: 'Online Courses', slug: 'online-courses' },
            { name: 'Guides & Cheatsheets', slug: 'guides-cheatsheets' },
          ],
        },
        {
          name: 'Audio & Music',
          slug: 'audio-and-music',
          description: 'Instrumentals, Afrobeats stems, SFX sound libraries, DAW project files',
          iconName: 'MusicNote',
          displayOrder: 7,
          subcategories: [
            { name: 'Beats & Instrumentals', slug: 'beats-instrumentals' },
            { name: 'Sound Effects Libraries', slug: 'sound-effects-libraries' },
            { name: 'Audio Samples', slug: 'audio-samples' },
          ],
        },
        {
          name: 'Video & Animation',
          slug: 'video-and-animation',
          description: 'Motion graphics, After Effects templates, Premiere LUTs, Cinematic transitions',
          iconName: 'Movie',
          displayOrder: 8,
          subcategories: [
            { name: 'Video Templates', slug: 'video-templates' },
            { name: 'Motion Graphics', slug: 'motion-graphics' },
            { name: 'Cinematic LUTs', slug: 'cinematic-luts' },
          ],
        },
        {
          name: 'Photography',
          slug: 'photography',
          description: 'Stock photos, African landscape collections, Lightroom presets',
          iconName: 'PhotoCamera',
          displayOrder: 9,
          subcategories: [
            { name: 'Lightroom Presets', slug: 'lightroom-presets' },
            { name: 'Stock Photos', slug: 'stock-photos' },
          ],
        },
        {
          name: 'Business & Productivity',
          slug: 'business-and-productivity',
          description: 'Financial models, Pitch decks, Notion systems, Operations management spreadsheets',
          iconName: 'TrendingUp',
          displayOrder: 10,
          subcategories: [
            { name: 'Financial Models (Excel)', slug: 'financial-models-excel' },
            { name: 'Investor Pitch Decks', slug: 'investor-pitch-decks' },
            { name: 'Notion Operating Systems', slug: 'notion-operating-systems' },
          ],
        },
        {
          name: 'Marketing',
          slug: 'marketing',
          description: 'Ad creatives, Funnel blueprints, Email sequences, Influencer kits',
          iconName: 'Campaign',
          displayOrder: 11,
          subcategories: [
            { name: 'Ad Templates', slug: 'ad-templates' },
            { name: 'Email Copy Sequences', slug: 'email-copy-sequences' },
            { name: 'Sales Funnels', slug: 'sales-funnels' },
          ],
        },
      ];

      for (const cat of initialData) {
        await this.prisma.category.create({
          data: {
            name: cat.name,
            slug: cat.slug,
            description: cat.description,
            iconName: cat.iconName,
            displayOrder: cat.displayOrder,
            subcategories: {
              create: cat.subcategories,
            },
          },
        });
      }
      this.logger.log('Seeded 11 initial product categories into PostgreSQL.');
    } catch (err) {
      // In disconnected mode, logger reports gracefully without crashing
      this.logger.warn(`Category seeding skipped: ${(err as Error).message}`);
    }
  }
}
