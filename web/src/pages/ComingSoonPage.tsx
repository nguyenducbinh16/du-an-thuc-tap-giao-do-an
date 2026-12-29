import React from 'react';

interface Props {
  title: string;
  service: string;
}

export const ComingSoonPage: React.FC<Props> = ({ title, service }) => (
  <div style={{ padding: 20, border: '1px dashed #cbd5e1', borderRadius: 8 }}>
    <h3>{title} {'\u2014'} S{'\u1EAF'}p ra m{'\u1EAF'}t</h3>
    <p>Ph{'\u1EE5'} thu{'\u1ED9'}c backend <code>{service}</code> ch{'\u01B0'}a tri{'\u1EC3'}n khai trong giai {'\u0111'}o{'\u1EA1'}n hi{'\u1EC7'}n t{'\u1EA1'}i.</p>
  </div>
);