(ns middleware-interceptors-demo.interceptors
  (:require [io.pedestal.interceptor :as interceptor]
            [io.pedestal.interceptor.chain :as chain]
            [cheshire.core :as json]))

;; https://pedestal.io/pedestal/0.6/guides/what-is-an-interceptor.html
;; https://pedestal.io/pedestal/0.6/reference/interceptors.html

(def logging-interceptor
  (interceptor/interceptor
    {:name ::logging
     :enter (fn [context]
              (println "Incoming request:" (get-in context [:request :uri]))
              context)
     :leave (fn [context]
              (println "Outgoing response:" (get-in context [:response :status]))
              context)}))

(def json-body-interceptor
  (interceptor/interceptor
    {:name ::json-body
     :enter (fn [context]
              (let [req (:request context)
                    body (slurp (:body req))
                    json-data (json/parse-string body true)]
                (assoc-in context [:request :json-body] json-data)))}))

(def handler-interceptor
  (interceptor/interceptor
    {:name ::handler
     :enter (fn [context]
              (assoc context :response
                     {:status 200
                      :headers {"Content-Type" "application/json"}
                      :body (json/generate-string
                              {:hello (get-in context [:request :json-body])})}))}))

(def routes
  #{["/hello" :post [logging-interceptor json-body-interceptor handler-interceptor]]})

(comment
  (let [interceptors [logging-interceptor json-body-interceptor handler-interceptor]
        initial-context {:request {:uri "/hello"
                                   :body "data.json"}}
        final-context (chain/execute initial-context interceptors)]
    (:response final-context)))
