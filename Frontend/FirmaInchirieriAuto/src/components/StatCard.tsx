import React from "react";
import styles from "./StatCard.module.css";

interface Props {
  title: string;
  value: string | number;
  color?: string;
}

export const StatCard: React.FC<Props> = ({
  title,
  value,
  color = "#3498db",
}) => {
  return (
    <div className={styles.card} style={{ borderLeft: `5px solid ${color}` }}>
      <h3 className={styles.value} style={{ color: color }}>
        {value}
      </h3>
      <p className={styles.title}>{title}</p>
    </div>
  );
};
