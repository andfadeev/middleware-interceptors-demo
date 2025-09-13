(ns middleware-interceptors-demo.middleware
  (:require [cheshire.core :as json]))

(defn wrap-logging
  "Naive logging middleware"
  [handler]
  (fn [request]
    (println "Incoming request:" (:uri request))
    (let [response (handler request)]
      (println "Outgoing response:" (:status response))
      response)))

(defn wrap-json-body
  "Middleware to decode JSON request body"
  [handler]
  (fn [request]
    (let [body (slurp (:body request))
          json-data (json/parse-string body true)
          request (assoc request :json-body json-data)]
      (handler request))))

(defn handler
  "HTTP request handler"
  [request]
  {:status 200
   :headers {"Content-Type" "application/json"}
   :body (json/generate-string {:hello (:json-body request)})})

(def app
  (-> handler
      wrap-json-body
      wrap-logging))

(comment
  (app {:uri "/ping"
        :body "data.json"}))
