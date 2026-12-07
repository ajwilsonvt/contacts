(function () {
    'use strict';

    angular.module('contactsApp').controller('NavController', ['$location', function ($location) {
        this.isActive = function (path) {
            return path === '/' ? $location.path() === '/' : $location.path().indexOf(path) === 0;
        };
    }]);
}());
