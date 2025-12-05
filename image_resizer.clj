(ns image-resizer
  (:import [javax.imageio ImageIO]
           [java.io File]
           [java.awt.image BufferedImage]
           [java.awt Graphics2D RenderingHints]))

(defn resize-image [input-path output-path max-width max-height]
  (let [original (ImageIO/read (File. input-path))
        ratio    (min (/ max-width (.getWidth original))
                      (/ max-height (.getHeight original)))
        new-w    (int (* (.getWidth original) ratio))
        new-h    (int (* (.getHeight original) ratio))
        resized  (BufferedImage. new-w new-h BufferedImage/TYPE_INT_RGB)
        g        (.createGraphics resized)]
    (doto g
      (.setRenderingHint RenderingHints/KEY_INTERPOLATION
                         RenderingHints/VALUE_INTERPOLATION_BILINEAR)
      (.drawImage original 0 0 new-w new-h nil)
      (.dispose))
    (ImageIO/write resized "jpg" (File. output-path))
    (println (str "Изображение сохранено: " output-path
                  " (" new-w "x" new-h ")"))))

;; Запуск: clj -M image_resizer.clj input.jpg output.jpg 800 600
(defn -main [& args]
  (if (< (count args) 4)
    (println "Использование: clj -M image_resizer.clj <вход> <выход> <макс_ширина> <макс_высота>")
    (let [[in out w h] args]
      (resize-image in out (Integer/parseInt w) (Integer/parseInt h)))))
