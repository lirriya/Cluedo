
CREATE DATABASE IF NOT EXISTS `cluedo_db` DEFAULT CHARACTER SET utf8 COLLATE utf8_general_ci;
USE `cluedo_db`;


CREATE TABLE `carnet_notes` (
  `proprietaire` varchar(50) NOT NULL,
  `personnage` varchar(50) NOT NULL,
  `nom_carte` varchar(50) NOT NULL,
  `statut` varchar(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

ALTER TABLE `carnet_notes`
  ADD PRIMARY KEY (`proprietaire`, `personnage`, `nom_carte`);