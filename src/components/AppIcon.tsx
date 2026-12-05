import React from 'react';
import {
  AudioLines,
  Camera,
  CheckSquare,
  Code2,
  Film,
  Gamepad2,
  GraduationCap,
  MessageSquare,
  NotebookPen,
  PlayCircle,
  Rocket,
  Shield,
  Sparkles,
  Users,
  Video,
  Wifi,
  Wrench,
} from 'lucide-react';
import { AppCategory, AppIconStyle, IconGlyph } from '../types/marketplace';

export function getCategoryIcon(category: AppCategory, className = 'w-5 h-5') {
  switch (category) {
    case 'Social Media':
      return <MessageSquare className={className} />;
    case 'Entertainment':
      return <PlayCircle className={className} />;
    case 'Photography':
      return <Camera className={className} />;
    case 'Video Editing':
      return <Film className={className} />;
    case 'Games':
      return <Gamepad2 className={className} />;
    case 'Productivity':
      return <CheckSquare className={className} />;
    case 'Tools':
      return <Wrench className={className} />;
    case 'Education':
      return <GraduationCap className={className} />;
  }
}

function getGlyphIcon(glyph: IconGlyph, className: string) {
  switch (glyph) {
    case 'pulse-chat':
      return <MessageSquare className={className} />;
    case 'circle-sync':
      return <Users className={className} />;
    case 'forest-stream':
      return <PlayCircle className={className} />;
    case 'sound-wave':
      return <AudioLines className={className} />;
    case 'shutter-pro':
      return <Camera className={className} />;
    case 'lens-lab':
      return <Sparkles className={className} />;
    case 'reel-forge':
      return <Film className={className} />;
    case 'motion-cut':
      return <Video className={className} />;
    case 'cyber-drift':
      return <Gamepad2 className={className} />;
    case 'shadow-arena':
      return <Shield className={className} />;
    case 'orbit-raid':
      return <Rocket className={className} />;
    case 'zen-notes':
      return <NotebookPen className={className} />;
    case 'task-matrix':
      return <CheckSquare className={className} />;
    case 'sys-pulse':
      return <Wrench className={className} />;
    case 'net-pulse':
      return <Wifi className={className} />;
    case 'code-spark':
      return <Code2 className={className} />;
  }
}

interface AppIconBadgeProps {
  iconStyle: AppIconStyle;
  size?: 'sm' | 'md' | 'lg';
  className?: string;
}

export const AppIconBadge: React.FC<AppIconBadgeProps> = ({
  iconStyle,
  size = 'md',
  className = '',
}) => {
  const sizeClasses = {
    sm: 'w-9 h-9 rounded-xl',
    md: 'w-14 h-14 rounded-2xl',
    lg: 'w-20 h-20 rounded-3xl',
  }[size];

  const iconSizes = {
    sm: 'w-4 h-4',
    md: 'w-7 h-7',
    lg: 'w-10 h-10',
  }[size];

  return (
    <div
      className={`shrink-0 flex items-center justify-center border ${sizeClasses} ${className}`}
      style={{
        background: `linear-gradient(135deg, ${iconStyle.gradientStart}, ${iconStyle.gradientEnd})`,
        borderColor: `${iconStyle.accentColor}66`,
        color: iconStyle.accentColor,
      }}
    >
      {getGlyphIcon(iconStyle.glyph, iconSizes)}
    </div>
  );
};
