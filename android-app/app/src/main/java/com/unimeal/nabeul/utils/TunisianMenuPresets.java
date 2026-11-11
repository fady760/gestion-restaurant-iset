package com.unimeal.nabeul.utils;

import com.unimeal.nabeul.models.Menu;
import java.util.ArrayList;
import java.util.List;

/**
 * Modèles et données de plats traditionnels tunisiens
 * spécifiques au Restaurant Universitaire de Nabeul et du Cap Bon.
 */
public class TunisianMenuPresets {

    public static class MenuPreset {
        public String title;
        public String mealService;
        public String starter;
        public String mainCourse;
        public String sideDish;
        public String dessert;
        public String beverage;
        public String description;

        public MenuPreset(String title, String mealService, String starter, String mainCourse,
                          String sideDish, String dessert, String beverage, String description) {
            this.title = title;
            this.mealService = mealService;
            this.starter = starter;
            this.mainCourse = mainCourse;
            this.sideDish = sideDish;
            this.dessert = dessert;
            this.beverage = beverage;
            this.description = description;
        }

        @Override
        public String toString() {
            return title + " (" + (Constants.SERVICE_LUNCH.equals(mealService) ? "Déjeuner" : "Dîner") + ")";
        }
    }

    /**
     * Liste des menus types tunisiens du Restaurant Universitaire de Nabeul.
     */
    public static List<MenuPreset> getPresets() {
        List<MenuPreset> list = new ArrayList<>();

        // Vendredi - Déjeuner (Traditionnel Nabeul)
        list.add(new MenuPreset(
                "Vendredi Traditionnel — Couscous au Poisson de Nabeul",
                Constants.SERVICE_LUNCH,
                "Salade Méchouia aux olives & thon",
                "Couscous au mérou frais et légumes du Cap Bon",
                "Piments doux grillés & sauce parfumée",
                "Oranges douces de Nabeul",
                "Eau minérale Safia",
                "Grand couscous traditionnel au poisson frais, spécialité côtière de Nabeul."
        ));

        // Vendredi - Déjeuner Alternatif
        list.add(new MenuPreset(
                "Vendredi — Couscous à l'Agneau et Pois Chiches",
                Constants.SERVICE_LUNCH,
                "Salade Tunisienne au thon",
                "Couscous à la viande d'agneau et courgettes",
                "Sauce rouge épicée au carvi",
                "Dattes Deglet Nour du Sud",
                "Lait fermenté (Lben)",
                "Couscous du vendredi préparé selon la pure tradition tunisienne."
        ));

        // Mercredi - Déjeuner (Jour Pâtes Piquantes)
        list.add(new MenuPreset(
                "Mercredi — Makrouna Fell Piquante au Poulet",
                Constants.SERVICE_LUNCH,
                "Brik à l'œuf et thon de Mahdia",
                "Makrouna fell à la sauce piquante et poulet fermier",
                "Pain tabouna artisanal",
                "Makroudh de Kairouan au miel",
                "Eau minérale Safia",
                "Les fameuses pâtes tunisiennes bien relevées à la harissa nabeulienne."
        ));

        // Lundi - Déjeuner
        list.add(new MenuPreset(
                "Lundi — Loubia Tunisienne au Bœuf Fondant",
                Constants.SERVICE_LUNCH,
                "Chorba Frik à l'agneau",
                "Loubia au bœuf mijoté et sauce tomate épicée",
                "Riz blanc au curcuma",
                "Oranges de Nabeul",
                "Eau minérale",
                "Ragoût traditionnel de haricots blancs au bœuf fondant."
        ));

        // Mardi - Déjeuner
        list.add(new MenuPreset(
                "Mardi — Riz Djerbien à la Vapeur",
                Constants.SERVICE_LUNCH,
                "Salade Omek Houria aux œufs et olives",
                "Riz Djerbien à la vapeur aux légumes frais, persil et foie",
                "Pain de campagne",
                "Fruits de saison (Pêches de Mornag)",
                "Jus de citronnade fraîche",
                "Plat du sud tunisien cuit à la vapeur avec herbes fraîches et épices."
        ));

        // Jeudi - Déjeuner
        list.add(new MenuPreset(
                "Jeudi — Mosli d'Agneau au Four",
                Constants.SERVICE_LUNCH,
                "Tajine Tunisien au poulet et fromage",
                "Mosli d'agneau au four aux pommes de terre et tomates",
                "Pommes au four & piments grillés",
                "Crème dessert traditionnelle (Bouza)",
                "Eau minérale Marwa",
                "Plat mijoté au four doré avec ail, carvi et coriandre."
        ));

        // Soir - Dîner Ojja
        list.add(new MenuPreset(
                "Dîner — Ojja Merguez Artisanale aux Œufs",
                Constants.SERVICE_DINNER,
                "Salade Tunisienne au concombre et menthe",
                "Ojja aux merguez traditionnelles et œufs pochés",
                "Pain tabouna artisanal",
                "Yaourt nature",
                "Eau minérale",
                "Dîner rapide et savoureux typiquement tunisien."
        ));

        // Soir - Dîner Kafteji
        list.add(new MenuPreset(
                "Dîner — Kafteji Tunisien & Foie Grillé",
                Constants.SERVICE_DINNER,
                "Chorba Lsen Asfour (langue d'oiseau)",
                "Kafteji nabeulien concassé aux œufs et foie",
                "Frites fraîches maison",
                "Clémentines de Nabeul",
                "Eau minérale",
                "Légumes d'été frits et concassés avec piments et courge."
        ));

        // Soir - Dîner Tajine & Salade Méchouia
        list.add(new MenuPreset(
                "Dîner — Tajine Maadnous & Salade Méchouia",
                Constants.SERVICE_DINNER,
                "Salade Méchouia parfumée à l'huile d'olive",
                "Grand Tajine Tunisien au persil, poulet et fromage",
                "Pain baguette fraîche",
                "Fruits de saison",
                "Eau minérale Safia",
                "Repas léger du soir très apprécié par les étudiants."
        ));

        return list;
    }

    /**
     * Génère une liste de menus complets datés pour la semaine en cours
     * prêts à être injectés dans Firestore.
     */
    public static List<Menu> generateWeekMenus(String startDate) {
        List<Menu> menus = new ArrayList<>();
        List<MenuPreset> presets = getPresets();
        List<String> nextDays = DateUtils.getNextDays(7);

        // Créer les menus pour les jours à venir
        for (int i = 0; i < Math.min(presets.size(), nextDays.size()); i++) {
            MenuPreset preset = presets.get(i);
            String menuDate = nextDays.get(i);

            Menu m = new Menu();
            m.setMenuName(preset.title);
            m.setDate(menuDate);
            m.setMealService(preset.mealService);
            m.setStarter(preset.starter);
            m.setMainCourse(preset.mainCourse);
            m.setSideDish(preset.sideDish);
            m.setDessert(preset.dessert);
            m.setBeverage(preset.beverage);
            m.setDescription(preset.description);
            m.setCapacity(Constants.SERVICE_LUNCH.equals(preset.mealService) ? 800 : 400);
            m.setStatus(Constants.MENU_STATUS_PUBLISHED);
            menus.add(m);
        }

        return menus;
    }
}
